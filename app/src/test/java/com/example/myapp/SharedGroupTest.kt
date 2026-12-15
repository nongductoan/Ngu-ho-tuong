package com.example.myapp

import com.example.myapp.data.SharedGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedGroupTest {
    private val validData = mapOf(
        "name" to "Đi du lịch",
        "ownerUid" to "uid001",
        "memberUids" to listOf(
            "uid001",
            "uid002",
            "uid003"
        )
    )

    @Test
    fun parseSharedGroupSuccessfully() {
        val group = SharedGroup.fromDocument(
            "group1",
            validData
        )

        assertEquals("group1", group.id)
        assertEquals("Đi du lịch", group.name)
        assertEquals("uid001", group.ownerUid)
        assertEquals(3, group.memberCount)
    }

    @Test
    fun identifyGroupOwner() {
        val group = SharedGroup.fromDocument(
            "group1",
            validData
        )

        assertTrue(group.isOwner("uid001"))
        assertFalse(group.isOwner("uid002"))
    }

    @Test
    fun identifyGroupMember() {
        val group = SharedGroup.fromDocument(
            "group1",
            validData
        )

        assertTrue(group.isMember("uid002"))
        assertTrue(group.isMember("uid003"))
    }

    @Test
    fun rejectUnknownMember() {
        val group = SharedGroup.fromDocument(
            "group1",
            validData
        )

        assertFalse(group.isMember("unknown"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectBlankGroupId() {
        SharedGroup.fromDocument(
            "",
            validData
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectBlankGroupName() {
        SharedGroup.fromDocument(
            "group1",
            validData + ("name" to "    ")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectMissingOwner() {
        SharedGroup.fromDocument(
            "group1",
            validData - "ownerUid"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectEmptyMembers() {
        SharedGroup.fromDocument(
            "group1",
            validData + (
                    "memberUids" to emptyList<String>()
                    )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectDuplicateMemberUids() {
        SharedGroup.fromDocument(
            "group1",
            validData + (
                    "memberUids" to listOf(
                        "uid001",
                        "uid001"
                    )
                    )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectOwnerOutsideGroup() {
        SharedGroup.fromDocument(
            "group1",
            validData + (
                    "ownerUid" to "uid999"
                    )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectInvalidMemberType() {
        SharedGroup.fromDocument(
            "group1",
            validData + (
                    "memberUids" to listOf(
                        "uid001",
                        123
                    )
                    )
        )
    }
}