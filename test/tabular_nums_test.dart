import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:msgs/features/banking/widgets/transaction_card.dart';
import 'package:msgs/features/inbox/widgets/thread_card.dart';
import 'package:msgs/features/otp/widgets/otp_card.dart';
import 'package:msgs/services/sms/categorization/otp_parser.dart';
import 'package:msgs/services/sms/models/thread_model.dart';
import 'package:msgs/ui/ui.dart';

final _testTheme = buildExpressiveTheme(Palette.concept.scheme(false));

Widget _wrap(Widget child) => MaterialApp(
  theme: _testTheme,
  home: Scaffold(body: Center(child: child)),
);

void _expectTabular(WidgetTester tester, String text) {
  final widget = tester.widget<Text>(find.text(text));
  expect(widget.style?.fontFeatures, contains(const FontFeature.tabularFigures()), reason: '"$text" should use tabular figures');
}

void main() {
  testWidgets('OtpCard uses tabular numerals for code and remaining time', (tester) async {
    await tester.pumpWidget(
      _wrap(OtpCard(otpData: OtpData(code: '482913', serviceName: 'Bank', validity: const Duration(minutes: 8)))),
    );

    _expectTabular(tester, '482913');
    _expectTabular(tester, '8 min left');
  });

  testWidgets('TransactionCard uses tabular numerals for amount', (tester) async {
    await tester.pumpWidget(
      _wrap(TransactionCard(data: TransactionData(amount: '2,450.00', isCredit: false, accountOrEntity: 'A/C …1234'))),
    );

    _expectTabular(tester, '−₹2,450.00');
  });

  testWidgets('ThreadCard uses tabular numerals for timestamp and unread badge', (tester) async {
    final now = DateTime.now();
    final thread = ThreadModel()
      ..id = 1
      ..address = '+15551234'
      ..senderName = 'Alex'
      ..lastMessage = 'On my way'
      ..timestamp = DateTime(now.year, now.month, now.day, 9, 41)
      ..unreadCount = 3;

    await tester.pumpWidget(
      _wrap(ThreadCard(thread: thread, dismissible: false, onTap: () {})),
    );

    _expectTabular(tester, '09:41');
    _expectTabular(tester, '3');
  });

  testWidgets('ExpressiveDock uses tabular numerals for unread badge', (tester) async {
    await tester.pumpWidget(
      _wrap(
        ExpressiveDock(
          selected: 0,
          onSelect: (_) {},
          destinations: const [
            DockDestination('chats', 'Chats', Icons.chat_bubble_outline_rounded, Icons.chat_bubble_rounded, TapMotion.flip),
            DockDestination(
              'unread',
              'Unread',
              Icons.mark_chat_unread_outlined,
              Icons.mark_chat_unread_rounded,
              TapMotion.wiggle,
              badge: 12,
            ),
          ],
        ),
      ),
    );

    _expectTabular(tester, '12');
  });
}
