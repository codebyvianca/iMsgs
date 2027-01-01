package com.msgs.ndev.app.data

object SectionBackStack {
    fun push(stack: List<InboxSection>, target: InboxSection): List<InboxSection> {
        val current = stack.lastOrNull()
        if (current == target) return stack
        val base = stack.ifEmpty { listOf(InboxSection.CHATS) }
        return base.filterNot { it == target } + target
    }

    fun pop(stack: List<InboxSection>): List<InboxSection> {
        return if (stack.size > 1) stack.dropLast(1) else listOf(InboxSection.CHATS)
    }

    fun current(stack: List<InboxSection>): InboxSection =
        stack.lastOrNull() ?: InboxSection.CHATS
}
