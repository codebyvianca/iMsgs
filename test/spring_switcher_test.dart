import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:msgs/ui/ui.dart';

final _testTheme = buildExpressiveTheme(Palette.concept.scheme(false));

void main() {
  testWidgets('ScreenHeader title swap with SpringCurve does not assert inside Interval', (tester) async {
    Widget buildHeader(String title) => MaterialApp(
      theme: _testTheme,
      home: Scaffold(body: ScreenHeader(title: title)),
    );

    await tester.pumpWidget(buildHeader('Messages'));
    await tester.pumpWidget(buildHeader('Unread'));

    // Pump across the full spring settle window where SpringCurve overshoots > 1.0.
    for (var i = 0; i < 40; i++) {
      await tester.pump(const Duration(milliseconds: 20));
    }

    expect(tester.takeException(), isNull);
    expect(find.text('Unread'), findsOneWidget);
  });
}
