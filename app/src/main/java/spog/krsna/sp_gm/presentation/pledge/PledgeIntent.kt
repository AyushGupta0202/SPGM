package spog.krsna.sp_gm.presentation.pledge

sealed class PledgeIntent {
    data class UpdatePledgeAmount(val amount: String) : PledgeIntent()
    object SubmitPledge : PledgeIntent()
    object ConfirmPledge : PledgeIntent()
    object DismissConfirmation : PledgeIntent()
    object ClearNavigation : PledgeIntent()
}

