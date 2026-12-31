import 'dart:math' as math;

import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:msgs/ui/ui.dart';

double _contrastRatio(Color a, Color b) {
  final la = a.computeLuminance();
  final lb = b.computeLuminance();
  final hi = math.max(la, lb);
  final lo = math.min(la, lb);
  return (hi + 0.05) / (lo + 0.05);
}

void _expectAccessible(ColorScheme scheme, String label) {
  final pairs = <(String, Color, Color)>[
    ('onSurface/surface', scheme.onSurface, scheme.surface),
    ('onSurfaceVariant/surface', scheme.onSurfaceVariant, scheme.surface),
    ('onSurfaceVariant/containerLow', scheme.onSurfaceVariant, scheme.surfaceContainerLow),
    ('onSurfaceVariant/container', scheme.onSurfaceVariant, scheme.surfaceContainer),
    ('onPrimary/primary', scheme.onPrimary, scheme.primary),
    ('onPrimaryContainer/primaryContainer', scheme.onPrimaryContainer, scheme.primaryContainer),
    ('onTertiary/tertiary', scheme.onTertiary, scheme.tertiary),
    ('onTertiaryContainer/tertiaryContainer', scheme.onTertiaryContainer, scheme.tertiaryContainer),
    ('onError/error', scheme.onError, scheme.error),
    ('onErrorContainer/errorContainer', scheme.onErrorContainer, scheme.errorContainer),
    ('primary/surface', scheme.primary, scheme.surface),
    ('error/surface', scheme.error, scheme.surface),
  ];
  for (final (name, fg, bg) in pairs) {
    final ratio = _contrastRatio(fg, bg);
    expect(ratio, greaterThanOrEqualTo(4.5), reason: '$label $name contrast $ratio < 4.5:1');
  }
}

void main() {
  test('appleNeutralScheme light meets WCAG >= 4.5:1 on all key text/surface pairs', () {
    _expectAccessible(appleNeutralScheme(false), 'Apple light');
  });

  test('appleNeutralScheme dark meets WCAG >= 4.5:1 on all key text/surface pairs', () {
    _expectAccessible(appleNeutralScheme(true), 'Apple dark');
  });

  test('resolveScheme honors Apple default, then wallpaper, then preset', () {
    final wallpaper = Palette.violet.scheme(false);
    expect(
      resolveScheme(settings: const ThemeSettings(), dark: false, wallpaper: wallpaper).primary,
      appleNeutralScheme(false).primary,
    );
    expect(
      resolveScheme(
        settings: const ThemeSettings(appleTheme: false, dynamicColor: true),
        dark: false,
        wallpaper: wallpaper,
      ).primary,
      wallpaper.primary,
    );
    expect(
      resolveScheme(
        settings: const ThemeSettings(appleTheme: false, dynamicColor: false, palette: Palette.concept),
        dark: false,
        wallpaper: wallpaper,
      ).primary,
      Palette.concept.scheme(false).primary,
    );
  });
}
