package pt.tiagodiasduarte.cabitools.sdk.domain.common

/** Why a repository call failed, by where the failure came from. [cause] is kept for debugging. */
public sealed interface DataError {
    public val cause: Throwable

    /** An Android system service failed, such as the package manager or `Build`. */
    public data class System(override val cause: Throwable) : DataError

    /** The local logs database failed. */
    public data class Local(override val cause: Throwable) : DataError
}
