import 'package:material_ui/material_ui.dart';

/// The Material 3 Expressive type scale on a single bundled variable font, Google Sans Flex
/// (SIL OFL 1.1).
///
/// The published M3 scale splits roles between Google Sans and Google Sans Text; the latter is not
/// licensed for third-party use. The split is an optical-size distinction, and the spec's own
/// tokens set `opsz` equal to the font size, so every style here pins `opsz` to its point size.
/// Tracking follows the published Google Sans scale, not the Roboto-tuned defaults.
///
/// Flutter's [TextTheme] has no emphasized slots, so those 15 styles live on the
/// [ExpressiveType] theme extension. Read them through `context.type`.
const String kFontFamily = 'GoogleSansFlex';

/// Tabular numerals for codes, currency amounts, timers, timestamps, and counts so columns and
/// updating digits never shift horizontally.
const List<FontFeature> kTabularNums = [FontFeature.tabularFigures()];

const int _regular = 400;
const int _medium = 500;
const int _bold = 700;

TextStyle _style(double size, double lineHeight, int weight, [double tracking = 0]) {
  final opsz = size.clamp(6.0, 144.0);
  return TextStyle(
    fontFamily: kFontFamily,
    fontSize: size,
    height: lineHeight / size,
    fontWeight: FontWeight.values[(weight ~/ 100) - 1],
    letterSpacing: tracking,
    fontVariations: [FontVariation('wght', weight.toDouble()), FontVariation('opsz', opsz)],
  );
}

TextTheme expressiveTextTheme() => TextTheme(
  displayLarge: _style(57, 62, _regular, -0.8),
  displayMedium: _style(45, 50, _regular, -0.6),
  displaySmall: _style(36, 42, _regular, -0.6),
  headlineLarge: _style(32, 38, _regular, -0.6),
  headlineMedium: _style(28, 34, _regular, -0.4),
  headlineSmall: _style(24, 30, _regular, -0.3),
  titleLarge: _style(22, 27, _regular, -0.3),
  titleMedium: _style(16, 22, _medium, -0.2),
  titleSmall: _style(14, 19, _medium, -0.1),
  bodyLarge: _style(16, 22, _regular, -0.1),
  bodyMedium: _style(14, 19, _regular),
  bodySmall: _style(12, 16, _regular, 0.1),
  labelLarge: _style(14, 20, _medium),
  labelMedium: _style(12, 16, _medium, 0.1),
  labelSmall: _style(11, 16, _medium, 0.1),
);

/// The 15 emphasized styles. Same size and line height as the base slot, heavier weight. Use them
/// to mark the one thing on a screen that matters most.
@immutable
class ExpressiveType extends ThemeExtension<ExpressiveType> {
  const ExpressiveType({
    required this.displayLargeEmphasized,
    required this.displayMediumEmphasized,
    required this.displaySmallEmphasized,
    required this.headlineLargeEmphasized,
    required this.headlineMediumEmphasized,
    required this.headlineSmallEmphasized,
    required this.titleLargeEmphasized,
    required this.titleMediumEmphasized,
    required this.titleSmallEmphasized,
    required this.bodyLargeEmphasized,
    required this.bodyMediumEmphasized,
    required this.bodySmallEmphasized,
    required this.labelLargeEmphasized,
    required this.labelMediumEmphasized,
    required this.labelSmallEmphasized,
  });

  factory ExpressiveType.standard() => ExpressiveType(
    displayLargeEmphasized: _style(57, 62, _bold, -0.8),
    displayMediumEmphasized: _style(36, 42, _bold, -0.6),
    displaySmallEmphasized: _style(32, 38, _bold, -0.6),
    headlineLargeEmphasized: _style(28, 34, _bold, -0.5),
    headlineMediumEmphasized: _style(24, 30, _bold, -0.4),
    headlineSmallEmphasized: _style(20, 25, _bold, -0.3),
    titleLargeEmphasized: _style(18, 23, _medium, -0.2),
    titleMediumEmphasized: _style(16, 22, _bold, -0.2),
    titleSmallEmphasized: _style(14, 19, _bold, -0.1),
    bodyLargeEmphasized: _style(16, 22, _medium, -0.1),
    bodyMediumEmphasized: _style(14, 19, _medium),
    bodySmallEmphasized: _style(12, 16, _medium, 0.1),
    labelLargeEmphasized: _style(14, 20, _bold),
    labelMediumEmphasized: _style(12, 16, _bold, 0.1),
    labelSmallEmphasized: _style(11, 16, _bold, 0.1),
  );

  final TextStyle displayLargeEmphasized;
  final TextStyle displayMediumEmphasized;
  final TextStyle displaySmallEmphasized;
  final TextStyle headlineLargeEmphasized;
  final TextStyle headlineMediumEmphasized;
  final TextStyle headlineSmallEmphasized;
  final TextStyle titleLargeEmphasized;
  final TextStyle titleMediumEmphasized;
  final TextStyle titleSmallEmphasized;
  final TextStyle bodyLargeEmphasized;
  final TextStyle bodyMediumEmphasized;
  final TextStyle bodySmallEmphasized;
  final TextStyle labelLargeEmphasized;
  final TextStyle labelMediumEmphasized;
  final TextStyle labelSmallEmphasized;

  @override
  ExpressiveType copyWith() => this;

  @override
  ExpressiveType lerp(ExpressiveType? other, double t) => this;
}
