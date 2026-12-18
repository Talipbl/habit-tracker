package com.talipblnd.habittracker.ui.feedback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserFeedbackViewModelTest {

    @Test
    fun show_setsMessageRes() {
        val vm = UserFeedbackViewModel()
        vm.show(42)
        assertEquals(42, vm.message.value?.res)
    }

    @Test
    fun consume_clearsMessageRes() {
        val vm = UserFeedbackViewModel()
        vm.show(7)
        vm.consume()
        assertNull(vm.message.value)
    }

    @Test
    fun show_replacesPreviousMessage() {
        val vm = UserFeedbackViewModel()
        vm.show(1)
        vm.show(2)
        assertEquals(2, vm.message.value?.res)
        assertNull(vm.message.value?.text)
    }

    @Test
    fun showText_replacesResourceMessage() {
        val vm = UserFeedbackViewModel()
        vm.show(1)
        vm.showText("7 günlük seri açıldı")
        assertEquals("7 günlük seri açıldı", vm.message.value?.text)
        assertNull(vm.message.value?.res)
    }
}
