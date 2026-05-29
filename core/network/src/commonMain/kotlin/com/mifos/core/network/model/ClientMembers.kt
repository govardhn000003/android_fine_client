package com.mifos.core.network.model
import com.mifos.core.model.objects.databaseobjects.Status
import com.mifos.room.entities.client.ClientStatusEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ClientMembers(
    @SerialName("id"                     ) var id                     : Int?                    = null,
    @SerialName("accountNo"              ) var accountNo              : String?                 = null,
    @SerialName("externalId"             ) var externalId             : String?                 = null,
    @SerialName("status"                 ) var status                 : ClientStatusEntity?     = ClientStatusEntity(),
    @SerialName("subStatus"              ) var subStatus              : SubStatus?              = SubStatus(),
    @SerialName("active"                 ) var active                 : Boolean?                = null,
    @SerialName("activationDate"         ) var activationDate         : List<Int>?              = null,
    @SerialName("firstname"              ) var firstname              : String?                 = null,
    @SerialName("middlename"             ) var middlename             : String?                 = null,
    @SerialName("lastname"               ) var lastname               : String?                 = null,
    @SerialName("displayName"            ) var displayName            : String?                 = null,
    @SerialName("mobileNo"               ) var mobileNo               : String?                 = null,
    @SerialName("emailAddress"           ) var emailAddress           : String?                 = null,
    @SerialName("dateOfBirth"            ) var dateOfBirth            : List<Int>?              = null,
    @SerialName("gender"                 ) var gender                 : Gender?                 = Gender(),
    @SerialName("clientType"             ) var clientType             : ClientType?             = ClientType(),
    @SerialName("clientClassification"   ) var clientClassification   : ClientClassification?   = ClientClassification(),
    @SerialName("isStaff"                ) var isStaff                : Boolean?                = null,
    @SerialName("officeId"               ) var officeId               : Int?                    = null,
    @SerialName("officeName"             ) var officeName             : String?                 = null,
    @SerialName("imageId"                ) var imageId                : Int?                    = null,
    @SerialName("imagePresent"           ) var imagePresent           : Boolean?                = null,
    @SerialName("staffId"                ) var staffId                : Int?                    = null,
    @SerialName("staffName"              ) var staffName              : String?                 = null,
    @SerialName("timeline"               ) var timeline               : Timeline?               = Timeline(),
    @SerialName("savingsAccountId"       ) var savingsAccountId       : Int?                    = null,
    @SerialName("legalForm"              ) var legalForm              : LegalForm?              = LegalForm(),
    @SerialName("clientNonPersonDetails" ) var clientNonPersonDetails : ClientNonPersonDetails? = ClientNonPersonDetails()
)

@Serializable
data class Status(
    var code: String? = null,

    var value: String? = null,
    var id: Int? = null
)

@Serializable
data class SubStatus (

    @SerialName("active"    ) var active    : Boolean? = null,
    @SerialName("mandatory" ) var mandatory : Boolean? = null

)


@Serializable
data class Gender (

    @SerialName("id"   ) var id   : Int?    = null,
    @SerialName("name" ) var name : String? = null

)

@Serializable
data class ClientType (

    @SerialName("id"   ) var id   : Int?    = null,
    @SerialName("name" ) var name : String? = null

)

@Serializable
data class ClientClassification(@SerialName("id"   ) var id   : Int?    = null,
                                @SerialName("name" ) var name : String? = null)


@Serializable
data class Timeline (

    @SerialName("submittedOnDate"      ) var submittedOnDate      : List<Int>? = null,
    @SerialName("submittedByUsername"  ) var submittedByUsername  : String? = null,
    @SerialName("submittedByFirstname" ) var submittedByFirstname : String? = null,
    @SerialName("submittedByLastname"  ) var submittedByLastname  : String? = null,
    @SerialName("activatedOnDate"      ) var activatedOnDate      : List<Int>? = null,
    @SerialName("activatedByUsername"  ) var activatedByUsername  : String? = null,
    @SerialName("activatedByFirstname" ) var activatedByFirstname : String? = null,
    @SerialName("activatedByLastname"  ) var activatedByLastname  : String? = null

)

@Serializable
data class LegalForm (

    @SerialName("id"    ) var id    : Int?    = null,
    @SerialName("code"  ) var code  : String? = null,
    @SerialName("value" ) var value : String? = null

)

@Serializable
data object Constitution{}

@Serializable
data object MainBusinessLine{}

@Serializable
data class ClientNonPersonDetails (

    @SerialName("constitution"     ) var constitution     : Constitution?     = Constitution,
    @SerialName("mainBusinessLine" ) var mainBusinessLine : MainBusinessLine? = MainBusinessLine

)