package com.wetter.ski.core.consent

import com.wetter.ski.core.host.ConsentPurpose.ANALYTICS
import com.wetter.ski.core.host.ConsentPurpose.MAP_SERVICES
import org.junit.Assert.assertEquals
import org.junit.Test

class ServiceMappingTest {
    private val esri = CmpService("t-esri", "Esri ArcGIS Online", accepted = true, decidedAtMillis = 10)
    private val aws = CmpService("t-aws", "Amazon Web Services", accepted = true, decidedAtMillis = 20)
    private val ga = CmpService("t-ga", "Google Analytics for Firebase", accepted = false, decidedAtMillis = 30)

    @Test fun `purpose needs every one of its services`() {
        assertEquals(setOf(MAP_SERVICES), ServiceMapping().decision(listOf(esri, aws, ga)).granted)
        assertEquals(emptySet<Any>(), ServiceMapping().decision(listOf(esri, aws.copy(accepted = false))).granted)
    }

    @Test fun `a purpose without services in the configuration stays blocked`() =
        assertEquals(emptySet<Any>(), ServiceMapping().decision(listOf(ga.copy(accepted = true))).granted - ANALYTICS)

    @Test fun `template ids win over names`() {
        val mapping = ServiceMapping(templateIds = mapOf(MAP_SERVICES to setOf("t-esri")))
        assertEquals(listOf(esri), mapping.servicesFor(MAP_SERVICES, listOf(esri, aws)))
    }

    @Test fun `pay or okay needs every service of the configuration accepted`() {
        assertEquals(false, ServiceMapping().decision(listOf(esri, aws, ga)).allAccepted)
        assertEquals(true, ServiceMapping().decision(listOf(esri, aws, ga.copy(accepted = true))).allAccepted)
    }

    @Test fun `ignored services do not count for pay or okay`() =
        assertEquals(true, ServiceMapping(purIgnore = setOf("t-ga")).decision(listOf(esri, aws, ga)).allAccepted)

    @Test fun `decision date is the latest choice`() = assertEquals(
        30L,
        ServiceMapping().decision(listOf(esri, aws, ga)).decidedAtMillis
    )
}
