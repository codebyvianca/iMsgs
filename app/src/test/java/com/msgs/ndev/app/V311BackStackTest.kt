package com.msgs.ndev.app

import com.msgs.ndev.app.data.InboxSection
import com.msgs.ndev.app.data.SectionBackStack
import org.junit.Assert.assertEquals
import org.junit.Test

class V311BackStackTest {
    @Test
    fun pushAndPopRestorePreviousTabInsteadOfJumpingToChats() {
        var stack = listOf(InboxSection.CHATS)
        stack = SectionBackStack.push(stack, InboxSection.MONEY)
        stack = SectionBackStack.push(stack, InboxSection.CODES)
        assertEquals(InboxSection.CODES, SectionBackStack.current(stack))

        stack = SectionBackStack.pop(stack)
        assertEquals(InboxSection.MONEY, SectionBackStack.current(stack))

        stack = SectionBackStack.pop(stack)
        assertEquals(InboxSection.CHATS, SectionBackStack.current(stack))

        stack = SectionBackStack.pop(stack)
        assertEquals(InboxSection.CHATS, SectionBackStack.current(stack))
    }

    @Test
    fun revisitingExistingTabMovesItToTopWithoutDuplicates() {
        var stack = listOf(InboxSection.CHATS)
        stack = SectionBackStack.push(stack, InboxSection.UNREAD)
        stack = SectionBackStack.push(stack, InboxSection.MONEY)
        stack = SectionBackStack.push(stack, InboxSection.UNREAD)
        assertEquals(listOf(InboxSection.CHATS, InboxSection.MONEY, InboxSection.UNREAD), stack)
        assertEquals(InboxSection.MONEY, SectionBackStack.current(SectionBackStack.pop(stack)))
    }
}
