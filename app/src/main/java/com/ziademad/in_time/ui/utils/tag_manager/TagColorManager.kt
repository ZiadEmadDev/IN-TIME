package com.ziademad.in_time.ui.utils.tag_manager

import com.ziademad.in_time.network.tasks.Tag

class TagColorManager(private val colors: List<String> = TagColors.TAG_COLORS) {

    fun getTagColor(tagName: String, allTags: List<Tag>): Tag {

        val name = tagName.trim()

        if (name.isEmpty()) {
            return Tag("", "")
        }

        // Check if tag already exists
        val existingTag = allTags.firstOrNull {
            it.name.equals(name, ignoreCase = true)
        }

        // Keep the existing tag color
        if (existingTag != null) {
            return Tag(name, existingTag.color)
        }

        // Assign the next available color
        val nextColor = getNextColor(allTags)

        return Tag(name, nextColor)
    }

    private fun getNextColor(allTags: List<Tag>): String {

        if (colors.isEmpty()) return ""

        val lastColor = allTags.lastOrNull()?.color
            ?: return colors.first()

        val lastColorIndex = colors.indexOf(lastColor)

        return if (lastColorIndex == -1) {
            colors.first()
        } else {
            colors[(lastColorIndex + 1) % colors.size]
        }
    }
}