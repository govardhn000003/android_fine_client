/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.network

import com.mifos.core.common.utils.getInstanceUrl
import com.mifos.core.common.utils.getNonV1ApiBaseUrl
import com.mifos.core.datastore.UserPreferencesRepository
import com.mifos.core.network.apis.AuthApi
import com.mifos.core.network.apis.CentersApi
import com.mifos.core.network.apis.ClientApi
import com.mifos.core.network.apis.ClientIdentifierApi
import com.mifos.core.network.apis.DataTablesApi
import com.mifos.core.network.apis.GroupsApi
import com.mifos.core.network.apis.OfficesApi
import com.mifos.core.network.apis.StaffApi
import com.mifos.core.network.apis.UsersApi
/*
import com.mifos.core.network.apis.createCentersApi
import com.mifos.core.network.apis.createClientApi
import com.mifos.core.network.apis.createClientIdentifierApi
import com.mifos.core.network.apis.createDataTablesApi
import com.mifos.core.network.apis.createGroupsApi
import com.mifos.core.network.apis.createOfficesApi
import com.mifos.core.network.apis.createStaffApi
import com.mifos.core.network.apis.createUsersApi
*/
import com.mifos.core.network.services.CenterService
import com.mifos.core.network.services.ChargeService
import com.mifos.core.network.services.CheckerInboxService
import com.mifos.core.network.services.ClientAccountsService
import com.mifos.core.network.services.ClientService
import com.mifos.core.network.services.CollectionSheetService
import com.mifos.core.network.services.DataTableService
import com.mifos.core.network.services.DocumentService
import com.mifos.core.network.services.FixedDepositService
import com.mifos.core.network.services.GroupService
import com.mifos.core.network.services.LoanService
import com.mifos.core.network.services.MultiDocumentService
import com.mifos.core.network.services.NoteService
import com.mifos.core.network.services.OfficeService
import com.mifos.core.network.services.RecurringAccountService
import com.mifos.core.network.services.RunReportsService
import com.mifos.core.network.services.SavingsAccountService
import com.mifos.core.network.services.SearchService
import com.mifos.core.network.services.ShareAccountService
import com.mifos.core.network.services.StaffService
import com.mifos.core.network.services.SurveyService
/*
import com.mifos.core.network.services.createCenterService
import com.mifos.core.network.services.createChargeService
import com.mifos.core.network.services.createCheckerInboxService
import com.mifos.core.network.services.createClientAccountsService
import com.mifos.core.network.services.createClientService
import com.mifos.core.network.services.createCollectionSheetService
import com.mifos.core.network.services.createDataTableService
import com.mifos.core.network.services.createDocumentService
import com.mifos.core.network.services.createFixedDepositService
import com.mifos.core.network.services.createGroupService
import com.mifos.core.network.services.createLoanService
import com.mifos.core.network.services.createNoteService
import com.mifos.core.network.services.createOfficeService
import com.mifos.core.network.services.createRecurringAccountService
import com.mifos.core.network.services.createRunReportsService
import com.mifos.core.network.services.createSavingsAccountService
import com.mifos.core.network.services.createSearchService
import com.mifos.core.network.services.createShareAccountService
import com.mifos.core.network.services.createStaffService
import com.mifos.core.network.services.createSurveyService
*/
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient

class BaseApiManager(
    private val prefManager: UserPreferencesRepository,

    private val ktorfit: Ktorfit,
) {

    /*val authApi: AuthApi by lazy {
        ktorfit.create()
    }

    val userService: UserService by lazy {
        UserService(
            usersApi = ktorfit.create(),  // ❌ creating again, ✔ Works ❌ Not recommended
            authApi = authApi   //  inject here
        )
    }
*/
    val baseUrl = "http://192.168.10.59:8443/fineract-provider/api/" //10.57 //43.233
    val centerService: CenterService = ktorfit.create()//createCenterService()
    val accountsService: ClientAccountsService = ktorfit.create()//createClientAccountsService()
    val clientService: ClientService = ktorfit.create()//createClientService()
    val dataTableService: DataTableService = ktorfit.create()//createDataTableService()
    val loanService: LoanService = ktorfit.create()//createLoanService()
    val savingsService: SavingsAccountService = ktorfit.create()//createSavingsAccountService()
    val fixedDepositService: FixedDepositService = ktorfit.create()//createFixedDepositService()

    val recurringSavingsAccountService: RecurringAccountService = ktorfit.create()//createRecurringAccountService()
    val searchService: SearchService = ktorfit.create()//createSearchService()
    val groupService: GroupService = ktorfit.create()//createGroupService()
    val documentService: DocumentService = ktorfit.create()//createDocumentService()
    val officeService: OfficeService = ktorfit.create()//createOfficeService()
    val staffService: StaffService = ktorfit.create()//createStaffService()
    val surveyService: SurveyService = ktorfit.create()//createSurveyService()
    val chargeService: ChargeService = ktorfit.create()//createChargeService()
    val checkerInboxService: CheckerInboxService = ktorfit.create()//createCheckerInboxService()
    val collectionSheetService: CollectionSheetService = ktorfit.create()//createCollectionSheetService()
    val noteService: NoteService = ktorfit.create()//createNoteService()
    val runReportsService: RunReportsService = ktorfit.create()//createRunReportsService()
    val shareAccountService: ShareAccountService = ktorfit.create()//createShareAccountService()

    // sdk apis
    val clientIdentifiersApi: ClientIdentifierApi = ktorfit.create()//createClientIdentifierApi()
    val centerApi: CentersApi = ktorfit.create()//createCentersApi()
    val officeApi: OfficesApi = ktorfit.create()//createOfficesApi()
    val clientsApi: ClientApi = ktorfit.create()//createClientApi()
    val groupApi: GroupsApi = ktorfit.create()//createGroupsApi()
    val staffApi: StaffApi = ktorfit.create()//createStaffApi()
    val dataTableApi: DataTablesApi = ktorfit.create()//createDataTablesApi()

    //Change password Api
    val userPasswordChangeApi: UsersApi = ktorfit.create()//createUsersApi()


    // Raw Ktor client (NON-v1 APIs)
    private val httpClient = ktorfit.httpClient

    // NON-v1 bulk upload API
    val multiDocumentService by lazy {
        MultiDocumentService(
            httpClient = httpClient,
            baseUrl = prefManager
                .getServerConfig
                .value
                .getNonV1ApiBaseUrl()
        )
    }

    companion object {
        fun build(prefManager: UserPreferencesRepository): BaseApiManager {
            val ktorfitClient = KtorfitClient.builder()
                .httpClient(KtorHttpClient)
                .baseURL(prefManager.getServerConfig.value.getInstanceUrl())
                .build()

            return BaseApiManager(prefManager, ktorfitClient.ktorfit)
        }
    }
}
