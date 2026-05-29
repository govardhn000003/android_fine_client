package com.mifos.core.model.objects.groups

import kotlinx.serialization.Serializable

@Serializable
data class TransferGroupClientsPayload( val destinationGroupId: Int,

                                        val clients: List<TransferClientItem>,

                                        val inheritDestinationGroupLoanOfficer: Boolean = true,

                                        val transferActiveLoans: Boolean = true,
/*val destinationGroupId: Int,
                                       val inheritDestinationGroupLoanOfficer: Boolean = false,
                                       val note: String? = null,
                                       val locale: String = "en",
                                       val dateFormat: String = "dd MMMM yyyy",
                                       val transferDate: String*/)

@Serializable
data class TransferClientItem(
    val id: Int
)

@Serializable
data class TransferClientsResponse(
    val resourceId: Int,
)


@Serializable
data class GetAllGroupsIdFilterResponse(
    val id: Int,
    val accountNo: String,
    val name: String,
    val centerId: String? = null,
    val centerName: String? = null,
    val groupLevel: String? = null
)
