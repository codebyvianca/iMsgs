import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:msgs/ui/ui.dart';

final _testTheme = buildExpressiveTheme(Palette.concept.scheme(false));

Widget _wrap(Widget child, {required bool disableAnimations}) {
  return MaterialApp(
    theme: _testTheme,
    home: MediaQuery(
      data: MediaQueryData(disableAnimations: disableAnimations),
      child: Scaffold(body: Center(child: child)),
    ),
  );
}

void main() {
  group('Reduced motion', () {
    testWidgets('SpringBuilder snaps to target immediately when animations are disabled', (tester) async {
      final seen = <double>[];
      await tester.pumpWidget(
        _wrap(
          SpringBuilder(
            from: 0,
            value: 100,
            spring: Motion.dockIndicator,
            builder: (_, value, _) {
              seen.add(value);
              return Text('$value');
            },
          ),
          disableAnimations: true,
        ),
      );
      expect(seen.last, 100);
      expect(find.text('100.0'), findsOneWidget);

      await tester.pumpWidget(
        _wrap(
          SpringBuilder(
            value: 250,
            spring: Motion.dockIndicator,
            builder: (_, value, _) {
              seen.add(value);
              return Text('$value');
            },
          ),
          disableAnimations: true,
        ),
      );
      expect(seen.last, 250);
      expect(find.text('250.0'), findsOneWidget);
      expect(tester.hasRunningAnimations, isFalse);
    });

    testWidgets('SpringIn renders child without Transform when animations are disabled', (tester) async {
      const child = Text('Badge', key: Key('badge'));
      await tester.pumpWidget(_wrap(const SpringIn(child: child), disableAnimations: true));

      expect(find.byKey(const Key('badge')), findsOneWidget);
      expect(find.ancestor(of: find.byKey(const Key('badge')), matching: find.byType(Transform)), findsNothing);
    });

    testWidgets('ExpressiveLoadingIndicator stays static when animations are disabled', (tester) async {
      await tester.pumpWidget(_wrap(const ExpressiveLoadingIndicator(), disableAnimations: true));
      await tester.pumpAndSettle();

      expect(find.byType(ExpressiveLoadingIndicator), findsOneWidget);
      expect(tester.hasRunningAnimations, isFalse);
    });

    testWidgets('LuminousElastic skips Transform on press and still fires onTap when disabled', (tester) async {
      var tapped = false;
      await tester.pumpWidget(
        _wrap(
          LuminousElastic(
            onTap: () => tapped = true,
            child: const SizedBox(width: 80, height: 80, child: Text('Tap me')),
          ),
          disableAnimations: true,
        ),
      );

      final gesture = await tester.startGesture(tester.getCenter(find.text('Tap me')));
      await tester.pump(const Duration(milliseconds: 50));
      expect(find.ancestor(of: find.text('Tap me'), matching: find.byType(Transform)), findsNothing);

      await gesture.up();
      await tester.pumpAndSettle();
      expect(tapped, isTrue);
    });

    testWidgets('ExpressiveDock switches tab without icon spin when animations are disabled', (tester) async {
      var selected = 0;
      await tester.pumpWidget(
        _wrap(
          ExpressiveDock(
            selected: selected,
            onSelect: (i) => selected = i,
            destinations: const [
              DockDestination(
                'chats',
                'Chats',
                Icons.chat_bubble_outline_rounded,
                Icons.chat_bubble_rounded,
                TapMotion.flip,
              ),
              DockDestination(
                'unread',
                'Unread',
                Icons.mark_chat_unread_outlined,
                Icons.mark_chat_unread_rounded,
                TapMotion.wiggle,
              ),
            ],
          ),
          disableAnimations: true,
        ),
      );

      await tester.tap(find.byIcon(Icons.mark_chat_unread_outlined));
      await tester.pump(const Duration(milliseconds: 50));

      expect(selected, 1);
      final transforms = tester.widgetList<Transform>(
        find.ancestor(of: find.byIcon(Icons.mark_chat_unread_outlined), matching: find.byType(Transform)),
      );
      for (final t in transforms) {
        expect(t.transform, equals(Matrix4.identity()));
      }
    });
  });
}
