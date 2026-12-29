package ai.instatax.mobile

import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.QuoteSubmitRequest
import ai.instatax.mobile.data.ServiceItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * QA & Software Testing Suite for InstaTax.ai Mobile App
 */
class InstaTaxUnitTest {

    @Test
    fun testHomeCategoriesListNotEmpty() {
        val categories = DefaultServices.HOME_CATEGORIES
        assertEquals(8, categories.size, "Should have exactly 8 primary service categories")
        assertTrue(categories.any { it.title == "Start Business" })
        assertTrue(categories.any { it.title == "Protect Business" })
        assertTrue(categories.any { it.title == "Manage Business" })
        assertTrue(categories.any { it.title == "Grow Business" })
    }

    @Test
    fun testDefaultServicesCatalogStructure() {
        val services = DefaultServices.ITEMS
        assertTrue(services.isNotEmpty(), "Default service catalog must not be empty")

        val pvtLtd = services.firstOrNull { it.slug == "private-limited-company" }
        assertNotNull(pvtLtd, "Private Limited Company service must exist in catalog")
        assertEquals("Private Limited Company", pvtLtd.shortTitle)
        assertTrue(pvtLtd.startingFeeDisplay.isNotBlank(), "Starting fee display must be formatted")
        assertTrue(pvtLtd.packages.isNotEmpty(), "Service packages must be populated")
    }

    @Test
    fun testCategoryMatchingLogic() {
        val services = DefaultServices.ITEMS
        val startBizSvcs = services.filter { DefaultServices.matchesHomeCategory(it, "Start Business") }
        assertTrue(startBizSvcs.isNotEmpty(), "Start Business category should match related services")
        assertTrue(startBizSvcs.any { it.slug == "private-limited-company" })
    }

    @Test
    fun testStatutoryNotices() {
        val notices = DefaultServices.STATUTORY_NOTICES
        assertTrue(notices.isNotEmpty(), "Statutory notices must exist")
        assertTrue(notices.any { it.category == "GST" }, "GST notices should exist")
        assertTrue(notices.any { it.category == "ROC / MCA" }, "ROC notices should exist")
    }

    @Test
    fun testQuoteSubmitRequestDataModel() {
        val request = QuoteSubmitRequest(
            serviceSlug = "private-limited-company",
            serviceTitle = "Private Limited Company (11:00 AM) [Manual Transfer (UTR: UTR998877)]",
            estimatedFeeDisplay = "₹1,499*",
            fullName = "Test Client",
            phone = "9876543210",
            email = "client@example.com"
        )
        assertEquals("private-limited-company", request.serviceSlug)
        assertEquals("9876543210", request.phone)
        assertTrue(request.serviceTitle.contains("Manual Transfer"))
    }
}
