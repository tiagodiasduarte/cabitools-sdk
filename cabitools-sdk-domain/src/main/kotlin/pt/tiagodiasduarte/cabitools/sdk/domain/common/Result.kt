package pt.tiagodiasduarte.cabitools.sdk.domain.common

/** The outcome of a repository or use case call: the data, or the [DataError] that prevented it. */
public sealed class Result<out T> {
    public data class Success<T>(public val data: T) : Result<T>()

    public data class Failure(public val error: DataError) : Result<Nothing>()
}

/** Transforms the data of a [Result.Success]; a [Result.Failure] is returned unchanged. */
public inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Failure -> this
}
