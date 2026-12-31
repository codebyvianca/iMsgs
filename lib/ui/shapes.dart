import 'package:material_ui/material_ui.dart';

/// Shape tokens tuned to calm Apple geometry (circles, capsules, continuous rounded corners).
abstract final class Shapes {
  static RoundedRectangleBorder r(double radius) => RoundedRectangleBorder(borderRadius: BorderRadius.circular(radius));

  static final group = r(20);
  static final tile = r(16);
  static final hero = r(24);
  static final sheetGroup = r(16);
  static final row = r(12);
  static final pill = const StadiumBorder();
  static final chip = r(12);
  static final cta = r(14);
  static const circle = CircleBorder();
  static const sheet = RoundedRectangleBorder(borderRadius: BorderRadius.vertical(top: Radius.circular(28)));
}

/// A filled shape with centred content, the building block of badges and hero art.
class ShapeBox extends StatelessWidget {
  const ShapeBox({super.key, required this.size, required this.shape, required this.color, this.child});

  final double size;
  final ShapeBorder shape;
  final Color color;
  final Widget? child;

  @override
  Widget build(BuildContext context) => SizedBox.square(
    dimension: size,
    child: DecoratedBox(
      decoration: ShapeDecoration(shape: shape, color: color),
      child: child == null ? null : Center(child: child),
    ),
  );
}
