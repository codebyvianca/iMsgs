import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:msgs/ui/ui.dart';

final _testTheme = buildExpressiveTheme(Palette.concept.scheme(false));

Widget _wrap(Widget child, {bool highContrast = false}) {
  return MaterialApp(
    theme: _testTheme,
    home: MediaQuery(
      data: MediaQueryData(highContrast: highContrast),
      child: Scaffold(body: Center(child: child)),
    ),
  );
}

void main() {
  group('Glass', () {
    testWidgets('uses BackdropFilter when high contrast is off and blur > 0', (tester) async {
      await tester.pumpWidget(
        _wrap(
          Glass(
            shape: const StadiumBorder(),
            tint: _testTheme.colorScheme.surfaceContainerLow.withValues(alpha: 0.84),
            child: const SizedBox(width: 120, height: 48),
          ),
        ),
      );

      expect(find.byType(BackdropFilter), findsOneWidget);
    });

    testWidgets('falls back to opaque solid surface with outline border in high contrast', (tester) async {
      final tint = _testTheme.colorScheme.surfaceContainerLow.withValues(alpha: 0.72);
      await tester.pumpWidget(
        _wrap(
          Glass(
            shape: const StadiumBorder(),
            tint: tint,
            child: const SizedBox(width: 120, height: 48, key: Key('glass_child')),
          ),
          highContrast: true,
        ),
      );

      expect(find.byType(BackdropFilter), findsNothing);
      final surface = tester.widget<DecoratedBox>(
        find.ancestor(of: find.byKey(const Key('glass_child')), matching: find.byType(DecoratedBox)).first,
      );
      final deco = surface.decoration as ShapeDecoration;
      expect(deco.color, tint.withValues(alpha: 1.0));
      expect(deco.gradient, isNull);
      final border = deco.shape as StadiumBorder;
      expect(border.side.color, _testTheme.colorScheme.outline);
      expect(border.side.width, 1.5);
    });

    testWidgets('omits BackdropFilter when blur <= 0 and clamps gradient alphas', (tester) async {
      await tester.pumpWidget(
        _wrap(
          Glass(
            shape: const StadiumBorder(),
            tint: _testTheme.colorScheme.surfaceContainerLow.withValues(alpha: 0.96),
            blur: 0,
            child: const SizedBox(width: 120, height: 48, key: Key('glass_child')),
          ),
        ),
      );

      expect(find.byType(BackdropFilter), findsNothing);
      final surface = tester.widget<DecoratedBox>(
        find.ancestor(of: find.byKey(const Key('glass_child')), matching: find.byType(DecoratedBox)).first,
      );
      final deco = surface.decoration as ShapeDecoration;
      final gradient = deco.gradient as LinearGradient;
      for (final c in gradient.colors) {
        expect(c.a, inInclusiveRange(0.0, 1.0));
      }
    });
  });

  group('LuminousElastic bloom painter', () {
    testWidgets('does not request repaint when rebuilt with identical idle props', (tester) async {
      Widget buildTree() => _wrap(
        LuminousElastic(
          onTap: () {},
          child: const SizedBox(width: 80, height: 80, key: Key('tap_child')),
        ),
      );

      await tester.pumpWidget(buildTree());
      final first = tester.widget<CustomPaint>(
        find.ancestor(of: find.byKey(const Key('tap_child')), matching: find.byType(CustomPaint)).first,
      ).foregroundPainter!;

      await tester.pumpWidget(buildTree());
      final second = tester.widget<CustomPaint>(
        find.ancestor(of: find.byKey(const Key('tap_child')), matching: find.byType(CustomPaint)).first,
      ).foregroundPainter!;

      expect(second.shouldRepaint(first), isFalse);
    });
  });

  group('ExpressiveDock layout', () {
    testWidgets('fits comfortably inside a 363dp phone with 4 tabs + add button', (tester) async {
      await tester.pumpWidget(
        _wrap(
          ExpressiveDock(
            selected: 0,
            onSelect: (_) {},
            onAdd: () {},
            destinations: const [
              DockDestination('chats', 'Chats', Icons.chat_bubble_outline_rounded, Icons.chat_bubble_rounded, TapMotion.flip),
              DockDestination('unread', 'Unread', Icons.mark_chat_unread_outlined, Icons.mark_chat_unread_rounded, TapMotion.wiggle),
              DockDestination('money', 'Money', Icons.account_balance_wallet_outlined, Icons.account_balance_wallet_rounded, TapMotion.halfTurn),
              DockDestination('search', 'Search', Icons.search_rounded, Icons.search_rounded, TapMotion.fullTurn),
            ],
          ),
        ),
      );

      final size = tester.getSize(find.byType(ExpressiveDock));
      expect(size.width, lessThanOrEqualTo(324));
      expect(size.height, 64);
    });
  });
}
