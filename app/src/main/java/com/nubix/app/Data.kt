package com.nubix.app

enum class FType { IMAGE, VIDEO, AUDIO, DOC, APK, ARCHIVE }
enum class ThemeMode { DARK, LIGHT, SYSTEM }
enum class SortBy { NAME, DATE, SIZE }

data class FileItem(val name: String, val mb: Double, val date: String, val ageDays: Int, val type: FType, val path: String) {
    val size: String get() = when { mb >= 1024 -> "%.1f GB".format(mb / 1024); mb >= 1 -> "%.1f MB".format(mb); else -> "${(mb * 1024).toInt()} KB" }
}
data class FolderItem(val name: String, val items: Int)

/** Swap this for a real implementation (MediaStore / SAF) in a later phase. */
interface FileRepository {
    fun files(): List<FileItem>
    fun folders(): List<FolderItem>
    fun cloudFolders(): List<String>
}

object MockRepository : FileRepository {
    private val data = listOf(
        FileItem("Q4_Strategy_Deck.pdf", 8.4, "Today, 09:12", 0, FType.DOC, "Documents"),
        FileItem("IMG_20261128_1842.jpg", 4.1, "Yesterday", 1, FType.IMAGE, "Camera"),
        FileItem("Barcelona_Trip.mp4", 612.0, "Nov 27", 3, FType.VIDEO, "Movies"),
        FileItem("Midnight_City.flac", 31.7, "Nov 25", 5, FType.AUDIO, "Music"),
        FileItem("Screenshot_Nubix.png", 1.2, "Nov 24", 6, FType.IMAGE, "Screenshots"),
        FileItem("Invoice_1042.pdf", 220.0 / 1024, "Nov 22", 8, FType.DOC, "Downloads"),
        FileItem("Design_Assets.zip", 148.0, "Nov 20", 10, FType.ARCHIVE, "Downloads"),
        FileItem("notes_installer.apk", 42.5, "Nov 18", 12, FType.APK, "Downloads"),
        FileItem("Keynote_Rehearsal.mov", 1740.0, "Nov 15", 15, FType.VIDEO, "Movies"),
        FileItem("Budget_2027.xlsx", 0.9, "Nov 12", 18, FType.DOC, "Documents"),
        FileItem(".private_notes.txt", 0.02, "Nov 10", 20, FType.DOC, "Documents"),
    )
    override fun files() = data
    override fun folders() = listOf(FolderItem("Camera", 1284), FolderItem("Screenshots", 342), FolderItem("Downloads", 87),
        FolderItem("Documents", 156), FolderItem("Music", 920), FolderItem("Movies", 34))
    override fun cloudFolders() = listOf("Personal", "Photos", "Documents", "Videos", "Backups")
}
