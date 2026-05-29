package com.mifos.core.network.model
import com.mifos.room.entities.group.GroupDateEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class GroupClientsResponse(
    @SerialName("id"             ) var groupId             : Int?                     = null,
    @SerialName("accountNo"      ) var accountNo      : String?                  = null,
    @SerialName("name"           ) var groupName           : String?                  = null,
    @SerialName("status"         ) var status         : Status?                  = Status(),
    @SerialName("active"         ) var active         : Boolean?                 = null,
    @SerialName("activationDate" ) var activationDate : List<Int>?               = null,
    @SerialName("officeId"       ) var officeId       : Int?                     = null,
    @SerialName("officeName"     ) var officeName     : String?                  = null,
    @SerialName("centerId"       ) var centerId       : Int?                     = null,
    @SerialName("centerName"     ) var centerName     : String?                  = null,
    @SerialName("staffId"        ) var staffId        : Int?                     = null,
    @SerialName("staffName"      ) var staffName      : String?                  = null,
    @SerialName("hierarchy"      ) var hierarchy      : String?                  = null,
    @SerialName("groupLevel"     ) var groupLevel     : String?                  = null,
    @SerialName("clientMembers"  ) var clientMembers  : ArrayList<ClientMembers> = arrayListOf(),
    @SerialName("timeline"       ) var timeline       : Timeline?                = Timeline()
)


fun Timeline.toGroupDateEntity(groupId: Int?): GroupDateEntity {

    val date = this.submittedOnDate

    return GroupDateEntity(
        groupId = groupId?.toLong() ?: 0L,
        chargeId = 0, // default (not provided in this API)

        day = if ((date?.size?: 0) > 2) date?.get(2) ?: 0 else 0,
        month = if ((date?.size ?: 0) > 1) date?.get(1)?: 0 else 0,
        year = if ((date?.isNotEmpty() == true)) date[0] else 0

    )
}
