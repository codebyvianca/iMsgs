package com.msgs.ndev.app.updater

data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int =
        compareValuesBy(this, other, SemVer::major, SemVer::minor, SemVer::patch)

    companion object {
        private val semVerRegex = Regex("""^v?(\d+)(?:\.(\d+))?(?:\.(\d+))?.*$""", RegexOption.IGNORE_CASE)

        fun parse(raw: String): SemVer? {
            val match = semVerRegex.matchEntire(raw.trim()) ?: return null
            val major = match.groupValues[1].toIntOrNull() ?: return null
            val minor = match.groupValues[2].toIntOrNull() ?: 0
            val patch = match.groupValues[3].toIntOrNull() ?: 0
            return SemVer(major, minor, patch)
        }

        fun isNewer(remoteTag: String, currentVersion: String): Boolean {
            val remote = parse(remoteTag) ?: return false
            val current = parse(currentVersion) ?: return false
            return remote > current
        }
    }
}
