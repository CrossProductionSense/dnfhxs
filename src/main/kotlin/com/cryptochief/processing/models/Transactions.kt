package com.cryptochief.processing.models

import com.cryptochief.processing.Chain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

public object TxType {
    public const val NATIVE: String = "native"
    public const val TOKEN: String = "token"
    public const val CONTRACT: String = "contract"
}

public object TxStatus {
    public const val SIGNED: String = "signed"
    public const val BROADCASTING: String = "broadcasting"
    public const val BROADCASTED: String = "broadcasted"
    public const val CONFIRMED: String = "confirmed"
    public const val FAILED: String = "failed"
    public const val EXPIRED: String = "expired"

    /**
     * EVM: replaced by a newer signature from the same address before it was executed;
     * `error_reason` is `SUPERSEDED_BY:<new uuid>`.
     */
    public const val CANCELLED: String = "cancelled"

    public val TERMINAL: Set<String> = setOf(CONFIRMED, FAILED, EXPIRED, CANCELLED)
}

@Serializable
public data class SolanaAccount(
    /** Base58 account address. */
    @SerialName("address") val address: String,
    @SerialName("is_signer") val isSigner: Boolean,
    @SerialName("is_writable") val isWritable: Boolean,
) {
    @Deprecated("Use address.", ReplaceWith("address"))
    public val pubkey: String get() = address

    public companion object {
        @Deprecated("Use address.", ReplaceWith("SolanaAccount(address = pubkey, isSigner = isSigner, isWritable = isWritable)"))
        public operator fun invoke(pubkey: String, isSigner: Boolean, isWritable: Boolean): SolanaAccount =
            SolanaAccount(address = pubkey, isSigner = isSigner, isWritable = isWritable)
    }
}

@Serializable
public data class ContractCall(
    @SerialName("to") val to: String,
    @SerialName("value") val value: String? = null,
    @SerialName("data") val data: String,
    @SerialName("accounts") val accounts: List<SolanaAccount>? = null,
    @SerialName("bounce") val bounce: Boolean? = null,
)

@Serializable
public data class SignTransactionRequest(
    @SerialName("network") val network: Chain,
    @SerialName("from_address") val fromAddress: String,
    @SerialName("type") val type: String,
    @SerialName("to_address") val toAddress: String? = null,
    @SerialName("value") val value: String? = null,
    @SerialName("contract") val contract: String? = null,
    @SerialName("calls") val calls: List<ContractCall>? = null,
    @SerialName("url_callback") val urlCallback: String? = null,
)

@Serializable
public data class SignTransactionResponse(
    @SerialName("uuid") val uuid: String = "",
    @SerialName("status") val status: String = "",
    @SerialName("signed_tx_hex") val signedTxHex: String = "",
    @SerialName("tx_hash") val txHash: String = "",
    @SerialName("expires_at") val expiresAt: String = "",
    @SerialName("chain_family") val chainFamily: String = "",
    @SerialName("network") val network: Chain? = null,
    /**
     * EVM: uuids of the earlier unexecuted signatures from the same address that this one
     * replaced; they turn [TxStatus.CANCELLED]. Empty when there were none.
     */
    @SerialName("superseded_uuids") val supersededUuids: List<String> = emptyList(),
)

@Serializable
public data class ExecuteTransactionRequest(
    @SerialName("uuid") val uuid: String,
    @SerialName("signed_tx_hex") val signedTxHex: String? = null,
)

/**
 * [SignTransactionRequest] without `url_callback` and `calls`: nothing is signed or sent.
 *
 * [full] = `true` quotes sending the whole spendable balance of [fromAddress]: leave [value]
 * null, and [EstimateTransactionResponse.value] is the amount to sign. Bitcoin, Litecoin,
 * Bitcoin Cash and Dogecoin, `native` only; otherwise refused with
 * [com.cryptochief.processing.ErrorCode.FULL_ESTIMATE_UNSUPPORTED], and [value] alongside with
 * [com.cryptochief.processing.ErrorCode.VALUE_NOT_ALLOWED_WITH_FULL].
 */
@Serializable
public data class EstimateTransactionRequest(
    @SerialName("network") val network: Chain,
    @SerialName("from_address") val fromAddress: String,
    @SerialName("type") val type: String = TxType.NATIVE,
    @SerialName("to_address") val toAddress: String? = null,
    @SerialName("value") val value: String? = null,
    @SerialName("contract") val contract: String? = null,
    @SerialName("full") val full: Boolean? = null,
) {
    @Deprecated("Binary compatibility with 0.16.1.", level = DeprecationLevel.HIDDEN)
    public constructor(
        network: Chain,
        fromAddress: String,
        type: String = TxType.NATIVE,
        toAddress: String? = null,
        value: String? = null,
        contract: String? = null,
    ) : this(
        network = network,
        fromAddress = fromAddress,
        type = type,
        toAddress = toAddress,
        value = value,
        contract = contract,
        full = null,
    )
}

/**
 * Price of a native or token transfer. On TRON the `fee_*`/`energy` breakdown is present and
 * [energyFee] + [bandwidthFee] + [activationFee] add up to the gross [estimatedFee]; on every
 * other network those fields are absent.
 */
@Serializable
public data class EstimateTransactionResponse(
    @SerialName("network") val network: Chain? = null,
    @SerialName("chain_family") val chainFamily: String = "",
    @SerialName("type") val type: String = "",
    @SerialName("from_address") val fromAddress: String = "",
    @SerialName("to_address") val toAddress: String = "",
    /** Estimated network fee in the native coin, human-readable. */
    @SerialName("estimated_fee") val estimatedFee: String = "",
    /** [estimatedFee] in USD; empty when no rate is available. */
    @SerialName("estimated_fee_fiat") val estimatedFeeFiat: String = "",
    /** Native coin the from-wallet must hold: fee + value for a native transfer, the fee alone for a token. */
    @SerialName("required") val required: String = "",
    /** [required] in USD; empty when no rate is available. */
    @SerialName("required_fiat") val requiredFiat: String = "",
    /**
     * Fee expected with the wallet's current energy pool (staked, delegated and rented energy)
     * counted in. TRON only, absent on other networks. Not a guarantee: the pool can run out
     * before the transaction is broadcast, and the burn falls back to [estimatedFee].
     */
    @SerialName("fee_expected") val feeExpected: String? = null,
    /** On-chain fee cap written into the transaction (`fee_limit`). TRON only. */
    @SerialName("fee_limit") val feeLimit: String? = null,
    /** Energy units the transfer needs. TRON only. */
    @SerialName("energy") val energy: Long? = null,
    /** TRX burned for energy when the pool does not cover it. TRON only. */
    @SerialName("energy_fee") val energyFee: String? = null,
    /** TRX burned for bandwidth. TRON only. */
    @SerialName("bandwidth_fee") val bandwidthFee: String? = null,
    /** TRX for activating the recipient address — a native transfer to a new address only. TRON only. */
    @SerialName("activation_fee") val activationFee: String? = null,
    /**
     * Full estimate only: the amount to sign, in base units — the spendable balance minus
     * [estimatedFee]. [required] is then the spendable balance itself.
     */
    @SerialName("value") val value: String? = null,
    /** Full estimate only: [value] in the native coin, human-readable. */
    @SerialName("sendable") val sendable: String? = null,
) {
    @Deprecated("Binary compatibility with 0.16.1.", level = DeprecationLevel.HIDDEN)
    public constructor(
        network: Chain? = null,
        chainFamily: String = "",
        type: String = "",
        fromAddress: String = "",
        toAddress: String = "",
        estimatedFee: String = "",
        estimatedFeeFiat: String = "",
        required: String = "",
        requiredFiat: String = "",
        feeExpected: String? = null,
        feeLimit: String? = null,
        energy: Long? = null,
        energyFee: String? = null,
        bandwidthFee: String? = null,
        activationFee: String? = null,
    ) : this(
        network = network,
        chainFamily = chainFamily,
        type = type,
        fromAddress = fromAddress,
        toAddress = toAddress,
        estimatedFee = estimatedFee,
        estimatedFeeFiat = estimatedFeeFiat,
        required = required,
        requiredFiat = requiredFiat,
        feeExpected = feeExpected,
        feeLimit = feeLimit,
        energy = energy,
        energyFee = energyFee,
        bandwidthFee = bandwidthFee,
        activationFee = activationFee,
        value = null,
        sendable = null,
    )
}

@Serializable
public data class TransactionInfo(
    @SerialName("uuid") val uuid: String = "",
    @SerialName("status") val status: String = "",
    @SerialName("network") val network: Chain = Chain(""),
    @SerialName("chain_family") val chainFamily: String? = null,
    @SerialName("from_address") val fromAddress: String = "",
    @SerialName("to_address") val toAddress: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("value") val value: String? = null,
    @SerialName("coin") val coin: String? = null,
    @SerialName("contract") val contract: String? = null,
    @SerialName("tx_hash") val txHash: String? = null,
    @SerialName("signed_tx_hex") val signedTxHex: String? = null,
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("nonce") val nonce: Long? = null,
    @SerialName("actual_fee") val actualFee: String? = null,
    @SerialName("actual_fee_fiat") val actualFeeFiat: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    /** Not sent by the API; read [errorReason]. */
    @SerialName("error") val error: String? = null,
    /**
     * Confirmations of the transaction. Always sent. 0 until it is in a block; grows while `broadcasted`.
     * Decide on [status], not on this count.
     */
    @SerialName("confirmations") val confirmations: Int = 0,
    /** Confirmations the network requires. Always sent. The transaction becomes `confirmed` at this count. */
    @SerialName("required_confirmations") val requiredConfirmations: Int = 0,
    /**
     * Why the transaction is `failed`, `expired` or `cancelled` (`SUPERSEDED_BY:<uuid>`), or why
     * a `signed` one could not be executed yet (`NONCE_GAP: missing_nonce=<n> blocking_uuid=<uuid>`,
     * `NONCE_ALREADY_USED: chain_nonce=<n>`).
     */
    @SerialName("error_reason") val errorReason: String? = null,
) {
    public val isTerminal: Boolean get() = status in TxStatus.TERMINAL
    public val succeeded: Boolean get() = status == TxStatus.CONFIRMED
}

@Serializable
public data class TransactionHistoryResponse(
    @SerialName("items") val items: List<TransactionInfo> = emptyList(),
    @SerialName("meta") val meta: HistoryMeta = HistoryMeta(),
)
