import 'dart:ui' show ColorFilter, ImageFilter;

import 'package:flutter/gestures.dart' show kTouchSlop;
import 'package:material_ui/material_ui.dart';

import 'motion.dart';
import 'theme/expressive_theme.dart';

/// A restrained glass surface: vertical sheen of [tint], calm elevation shadows, and (when paired
/// with [Glass]) a directional top/bottom specular rim.
ShapeDecoration glassDecoration(
  BuildContext context, {
  required ShapeBorder shape,
  required Color tint,
  double borderAlpha = .82,
  double shadowElevation = 14,
  bool glow = false,
}) {
  final dark = tint.computeLuminance() < .5;
  final a = tint.a;
  final border = dark ? Colors.white.withValues(alpha: .08) : Colors.black.withValues(alpha: .08);
  final outline = shape is OutlinedBorder ? shape.copyWith(side: BorderSide(color: border, width: .75)) : shape;
  return ShapeDecoration(
    shape: outline,
    gradient: LinearGradient(
      begin: Alignment.topCenter,
      end: Alignment.bottomCenter,
      colors: dark
          ? [
              tint.withValues(alpha: (a * 1.08).clamp(0.0, 1.0)),
              tint.withValues(alpha: a.clamp(0.0, 1.0)),
              tint.withValues(alpha: (a * .90).clamp(0.0, 1.0)),
            ]
          : [
              Colors.white.withValues(alpha: (a + .14).clamp(0.0, 1.0)),
              tint.withValues(alpha: a.clamp(0.0, 1.0)),
              tint.withValues(alpha: (a * .92).clamp(0.0, 1.0)),
            ],
    ),
    shadows: [
      if (shadowElevation > 0) ...[
        BoxShadow(
          color: Colors.black.withValues(alpha: dark ? .36 : .08),
          blurRadius: shadowElevation * .9,
          offset: Offset(0, shadowElevation * .28),
        ),
        BoxShadow(
          color: Colors.black.withValues(alpha: dark ? .26 : .06),
          blurRadius: shadowElevation * 1.8,
          offset: Offset(0, shadowElevation * .55),
        ),
      ],
      if (glow)
        BoxShadow(
          color: Colors.black.withValues(alpha: dark ? .24 : .05),
          blurRadius: 24,
          offset: const Offset(0, 8),
        ),
    ],
  );
}

/// Calm neutral drop shadow beneath floating controls (replaces the old colored glow).
List<BoxShadow> blueGlow(BuildContext context, {Color? color}) {
  final dark = context.isAppDark;
  return [BoxShadow(color: Colors.black.withValues(alpha: dark ? .36 : .10), blurRadius: 20, offset: const Offset(0, 8))];
}

/// Calm Apple-style press feedback for tappable surfaces:
/// buttons/pills scale smoothly to `0.96` on pointer-down with a subtle neutral tint wash;
/// list rows/tiles (`.tile`) use a tint wash only so scrolling content never wobbles.
/// Under reduced motion, scale is skipped and only the soft tint wash remains.
class LuminousElastic extends StatefulWidget {
  const LuminousElastic({
    super.key,
    required this.child,
    this.shape = const CircleBorder(),
    this.onTap,
    this.onLongPress,
    this.enabled = true,
    this.maxStretch = 0.0,
    this.maxTranslate = 0.0,
    this.bloomScale = 1.0,
    this.scaleOnPress = true,
    this.semanticLabel,
  });

  /// Compact preset for small round controls.
  const LuminousElastic.small({
    super.key,
    required this.child,
    this.shape = const CircleBorder(),
    this.onTap,
    this.onLongPress,
    this.enabled = true,
    this.semanticLabel,
  }) : maxStretch = 0.0,
       maxTranslate = 0.0,
       bloomScale = 1.0,
       scaleOnPress = true;

  /// Preset for rows and cards: subtle tint wash only, no scale/stretch wobble.
  const LuminousElastic.tile({
    super.key,
    required this.child,
    this.shape = const RoundedRectangleBorder(borderRadius: BorderRadius.all(Radius.circular(16))),
    this.onTap,
    this.onLongPress,
    this.enabled = true,
    this.semanticLabel,
  }) : maxStretch = 0.0,
       maxTranslate = 0.0,
       bloomScale = 1.0,
       scaleOnPress = false;

  final Widget child;
  final ShapeBorder shape;
  final VoidCallback? onTap;
  final VoidCallback? onLongPress;
  final bool enabled;
  final double maxStretch;
  final double maxTranslate;
  final double bloomScale;
  final bool scaleOnPress;
  final String? semanticLabel;

  @override
  State<LuminousElastic> createState() => _LuminousElasticState();
}

class _LuminousElasticState extends State<LuminousElastic> with TickerProviderStateMixin {
  late final _scale = AnimationController(vsync: this, value: 1, lowerBound: 0.9, upperBound: 1.0);
  late final _tint = AnimationController(vsync: this);
  late final Listenable _all = Listenable.merge([_scale, _tint]);

  Offset? _down;
  bool _pressed = false;
  bool _reduced = false;

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    final nextReduced = Motion.reduced(context);
    if (nextReduced != _reduced) {
      _reduced = nextReduced;
      if (_reduced) _scale.value = 1;
    }
  }

  @override
  void dispose() {
    _scale.dispose();
    _tint.dispose();
    super.dispose();
  }

  void _onDown(PointerDownEvent e) {
    if (!widget.enabled) return;
    _down = e.localPosition;
    _pressed = true;
    _tint.animateTo(1, duration: const Duration(milliseconds: 85), curve: Curves.easeOutCubic);
    if (!_reduced && widget.scaleOnPress) {
      _scale.animateTo(.96, duration: const Duration(milliseconds: 85), curve: Curves.easeOutCubic);
    }
  }

  void _onMove(PointerMoveEvent e) {
    if (!_pressed) return;
    if ((e.localPosition - _down!).distance > kTouchSlop) _release();
  }

  void _release() {
    if (!_pressed) return;
    _pressed = false;
    _tint.animateTo(0, duration: const Duration(milliseconds: 160), curve: Curves.easeOutCubic);
    if (!_reduced && widget.scaleOnPress) {
      _scale.animateTo(1, duration: const Duration(milliseconds: 160), curve: Curves.easeOutCubic);
    }
  }

  @override
  Widget build(BuildContext context) {
    final dark = context.isAppDark;
    final interactive = widget.enabled && (widget.onTap != null || widget.onLongPress != null);

    Widget content = AnimatedBuilder(
      animation: _all,
      child: widget.child,
      builder: (context, child) {
        final painted = ClipPath(
          clipper: ShapeBorderClipper(shape: widget.shape, textDirection: Directionality.of(context)),
          child: CustomPaint(
            foregroundPainter: _PressTintPainter(shape: widget.shape, dark: dark, alpha: _tint.value),
            child: child,
          ),
        );
        if (_reduced || !widget.scaleOnPress) return painted;
        return Transform.scale(scale: _scale.value, child: painted);
      },
    );

    if (interactive) {
      content = GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: widget.onTap,
        onLongPress: widget.onLongPress,
        child: content,
      );
    }

    return Semantics(
      button: interactive,
      enabled: widget.enabled,
      label: widget.semanticLabel,
      child: Listener(
        onPointerDown: _onDown,
        onPointerMove: _onMove,
        onPointerUp: (_) => _release(),
        onPointerCancel: (_) => _release(),
        child: content,
      ),
    );
  }
}

class _PressTintPainter extends CustomPainter {
  const _PressTintPainter({required this.shape, required this.dark, required this.alpha});

  final ShapeBorder shape;
  final bool dark;
  final double alpha;

  @override
  void paint(Canvas canvas, Size size) {
    if (size.isEmpty || alpha <= .01) return;
    final rect = Offset.zero & size;
    final path = shape.getOuterPath(rect);
    final color = dark ? Colors.white.withValues(alpha: .11 * alpha) : Colors.black.withValues(alpha: .06 * alpha);
    canvas.drawPath(path, Paint()..color = color);
  }

  @override
  bool shouldRepaint(_PressTintPainter old) => old.shape != shape || old.dark != dark || old.alpha != alpha;
}

/// Boosts backdrop saturation behind frosted glass (matching iOS / Safari `setToSaturation(1.45)`)
/// so scrolling content glows warmly through instead of washing out to muddy grey.
final _glassSaturationFilter = ColorFilter.matrix(_saturationMatrix(1.45));

List<double> _saturationMatrix(double s) {
  final inv = 1.0 - s;
  final r = 0.2126 * inv;
  final g = 0.7152 * inv;
  final b = 0.0722 * inv;
  return [
    r + s, g, b, 0, 0,
    r, g + s, b, 0, 0,
    r, g, b + s, 0, 0,
    0, 0, 0, 1, 0,
  ];
}

/// Directional specular rim light caught on the edge of curved glass: bright top highlight, quiet
/// hairline down the sides, and soft bottom reflection (adapted from `safari-for-android`'s `glassRim`).
class _GlassRimPainter extends CustomPainter {
  const _GlassRimPainter({required this.shape, required this.dark, required this.topAlpha});

  final ShapeBorder shape;
  final bool dark;
  final double topAlpha;

  @override
  void paint(Canvas canvas, Size size) {
    if (size.isEmpty) return;
    final rect = Offset.zero & size;
    final path = shape.getOuterPath(rect);
    final side = dark ? Colors.white.withValues(alpha: .07) : Colors.black.withValues(alpha: .08);
    final top = Colors.white.withValues(alpha: dark ? (.30 * topAlpha).clamp(0.0, 1.0) : topAlpha.clamp(0.0, 1.0));
    final bottom = Colors.white.withValues(alpha: dark ? (.15 * topAlpha).clamp(0.0, 1.0) : (topAlpha * .88).clamp(0.0, 1.0));
    final paint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.4
      ..shader = LinearGradient(
        begin: Alignment.topCenter,
        end: Alignment.bottomCenter,
        colors: [top, side, side, bottom],
        stops: const [0.0, 0.28, 0.72, 1.0],
      ).createShader(rect);
    canvas.drawPath(path, paint);
  }

  @override
  bool shouldRepaint(_GlassRimPainter old) => old.shape != shape || old.dark != dark || old.topAlpha != topAlpha;
}

/// A frosted Apple-style glass surface: backdrop is blurred and slightly saturated, tinted with a
/// subtle vertical sheen, and finished with a top/bottom specular rim. Falls back to an opaque
/// solid surface in high-contrast mode or when [blur] <= 0.
///
/// Uses [DecoratedBox] rather than `Container.decoration`, because Container insets its child by
/// the border width, which would squeeze fixed-width content such as the dock's items.
class Glass extends StatelessWidget {
  const Glass({
    super.key,
    required this.shape,
    required this.tint,
    required this.child,
    this.borderAlpha = .92,
    this.shadowElevation = 14,
    this.glow = false,
    this.blur = 20,
  });

  final ShapeBorder shape;
  final Color tint;
  final Widget child;
  final double borderAlpha;
  final double shadowElevation;
  final bool glow;
  final double blur;

  @override
  Widget build(BuildContext context) {
    final highContrast = MediaQuery.highContrastOf(context);
    final solid = highContrast || blur <= 0;
    final dark = tint.computeLuminance() < .5;
    final effectiveTint = solid ? tint.withValues(alpha: 1.0) : tint;
    final deco = glassDecoration(
      context,
      shape: shape,
      tint: effectiveTint,
      borderAlpha: borderAlpha,
      shadowElevation: shadowElevation,
      glow: glow,
    );
    final surfaceShape = highContrast && shape is OutlinedBorder
        ? (shape as OutlinedBorder).copyWith(side: BorderSide(color: context.colors.outline, width: 1.5))
        : (solid ? deco.shape : shape);
    final inner = DecoratedBox(
      decoration: ShapeDecoration(
        shape: surfaceShape,
        color: highContrast ? effectiveTint : null,
        gradient: highContrast ? null : deco.gradient,
      ),
      child: child,
    );
    final surface = solid
        ? inner
        : CustomPaint(
            foregroundPainter: _GlassRimPainter(shape: shape, dark: dark, topAlpha: borderAlpha),
            child: inner,
          );
    return DecoratedBox(
      decoration: ShapeDecoration(shape: shape, shadows: deco.shadows),
      child: ClipPath(
        clipper: ShapeBorderClipper(shape: shape),
        child: solid
            ? surface
            : BackdropFilter(
                filter: ImageFilter.compose(
                  outer: _glassSaturationFilter,
                  inner: ImageFilter.blur(sigmaX: blur, sigmaY: blur),
                ),
                child: surface,
              ),
      ),
    );
  }
}
