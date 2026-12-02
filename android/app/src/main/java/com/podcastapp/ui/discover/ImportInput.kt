package com.podcastapp.ui.discover

/** 一次粘贴最多处理的地址数，避免误贴长文本时发起过多请求。 */
internal const val MAX_IMPORT_LINKS = 50

private val LINK_IN_TEXT = Regex("""https?://\S+""")
private const val TRAILING_PUNCTUATION = ",;，；。)）]】>\"'"

/**
 * 把粘贴内容拆成待导入地址：按行拆分、去空行与重复项。
 * 单行夹带标题等文字时只取其中的 http(s) 链接（分享文本常见）。
 */
internal fun splitImportInputs(text: String): List<String> =
    text.lineSequence()
        .mapNotNull { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) {
                null
            } else {
                (LINK_IN_TEXT.find(trimmed)?.value ?: trimmed)
                    .trimEnd(*TRAILING_PUNCTUATION.toCharArray())
            }
        }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(MAX_IMPORT_LINKS)
        .toList()
