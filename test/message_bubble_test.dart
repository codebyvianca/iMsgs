import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:msgs/features/conversation/widgets/message_bubble.dart';
import 'package:msgs/ui/ui.dart';

final _testTheme = buildExpressiveTheme(Palette.concept.scheme(false));

Widget _wrap(
  Widget child, {
  bool disableAnimations = false,
  bool highContrast = false,
  TextScaler textScaler = TextScaler.noScaling,
}) {
  return MaterialApp(
    theme: _testTheme,
    builder: (context, appChild) => MediaQuery(
      data: MediaQueryData(
        disableAnimations: disableAnimations,
        highContrast: highContrast,
        textScaler: textScaler,
      ),
      child: appChild!,
    ),
    home: Scaffold(body: Center(child: child)),
  );
}

MessageBubble _bubble({String text = 'Hello world', List<String> media = const []}) => MessageBubble(
  messageText: text,
  isMe: true,
  timestamp: DateTime(2026, 12, 31, 9, 41),
  isFirstInGroup: true,
  isLastInGroup: true,
  media: media,
);

void main() {
  testWidgets('MessageBubble applies MediaQuery textScaler to RichText', (tester) async {
    await tester.pumpWidget(_wrap(_bubble(), textScaler: const TextScaler.linear(1.5)));

    final richText = tester.widget<RichText>(find.byType(RichText));
    expect(richText.textScaler, const TextScaler.linear(1.5));
  });

  testWidgets('long-press overlay skips blur and scale when animations are disabled', (tester) async {
    await tester.pumpWidget(_wrap(_bubble(), disableAnimations: true));

    await tester.longPress(find.byType(RichText));
    await tester.pump(const Duration(milliseconds: 100));

    expect(find.byType(InstagramZoomOverlay), findsOneWidget);
    expect(find.byType(BackdropFilter), findsNothing);
    expect(
      find.ancestor(of: find.byType(InstagramZoomOverlay), matching: find.byType(ScaleTransition)),
      findsNothing,
    );
  });

  testWidgets('long-press overlay omits BackdropFilter in high contrast mode', (tester) async {
    await tester.pumpWidget(_wrap(_bubble(), highContrast: true));

    await tester.longPress(find.byType(RichText));
    await tester.pump(const Duration(milliseconds: 100));

    expect(find.byType(InstagramZoomOverlay), findsOneWidget);
    expect(find.byType(BackdropFilter), findsNothing);
    expect(
      find.ancestor(of: find.byType(InstagramZoomOverlay), matching: find.byType(ScaleTransition)),
      findsOneWidget,
    );
  });

  testWidgets('horizontal drag does not translate the bubble after removing dead swipe stub', (tester) async {
    await tester.pumpWidget(_wrap(_bubble()));
    final before = tester.getTopLeft(find.byType(RichText));

    await tester.drag(find.byType(RichText), const Offset(-60, 0));
    await tester.pump();
    final after = tester.getTopLeft(find.byType(RichText));

    expect(after, before);
  });

  testWidgets('empty-text media bubble disables long-press Copy/Share overlay', (tester) async {
    await tester.pumpWidget(_wrap(_bubble(text: '', media: const ['file:///tmp/x.pdf|application/pdf'])));

    final gesture = tester.widget<GestureDetector>(find.descendant(of: find.byType(MessageBubble), matching: find.byType(GestureDetector)).first);
    expect(gesture.onLongPress, isNull);
    expect(find.byType(InstagramZoomOverlay), findsNothing);
  });

  testWidgets('tapping non-image MMS attachment shows preview message instead of image viewer', (tester) async {
    await tester.pumpWidget(_wrap(_bubble(text: '', media: const ['file:///tmp/x.pdf|application/pdf'])));

    await tester.tap(find.text('application/pdf'));
    await tester.pump();

    expect(find.text('Can’t preview application/pdf attachments yet'), findsOneWidget);
  });

  testWidgets('malformed MMS media entry without mime separator displays Attachment label', (tester) async {
    await tester.pumpWidget(_wrap(_bubble(text: '', media: const ['content://mms/part/42'])));

    expect(find.text('Attachment'), findsOneWidget);
    expect(find.text('content://mms/part/42'), findsNothing);
  });

  testWidgets('reuses TapGestureRecognizer across unrelated rebuilds', (tester) async {
    await tester.pumpWidget(_wrap(_bubble(text: 'Visit https://example.com')));
    final firstSpan = (tester.widget<RichText>(find.byType(RichText)).text as TextSpan).children!.last as TextSpan;
    final firstRecognizer = firstSpan.recognizer;

    // Trigger rebuild with changed grouping flag only.
    await tester.pumpWidget(
      _wrap(
        MessageBubble(
          messageText: 'Visit https://example.com',
          isMe: true,
          timestamp: DateTime(2026, 12, 31, 9, 41),
          isFirstInGroup: false,
          isLastInGroup: true,
        ),
      ),
    );
    final secondSpan = (tester.widget<RichText>(find.byType(RichText)).text as TextSpan).children!.last as TextSpan;
    expect(secondSpan.recognizer, same(firstRecognizer));
  });
}
