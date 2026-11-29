package com.pulseloop.grafana

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.IOException

class GrafanaCloudExporterTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    // ------------------------------------------------------------------
    // Transport (post)
    // ------------------------------------------------------------------

    @Test
    fun `post sends line body as text plain and accepts 2xx`() {
        server.enqueue(MockResponse().setResponseCode(204))

        GrafanaCloudExporter.post(
            server.url("/api/v1/push/influx/write").toString(),
            "Basic dXNlcjpwdw==",
            "pulseloop,device=ring heart_rate=76",
        )

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/api/v1/push/influx/write", recorded.path)
        assertEquals(
            "Basic dXNlcjpwdw==",
            recorded.getHeader("Authorization"),
        )
        assertTrue(recorded.getHeader("Content-Type")!!.startsWith("text/plain"))
        assertEquals("pulseloop,device=ring heart_rate=76", recorded.body.readUtf8())
    }

    @Test
    fun `post without credentials sends no authorization header`() {
        server.enqueue(MockResponse().setResponseCode(200))

        GrafanaCloudExporter.post(server.url("/write").toString(), null, "m f=1")

        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `post throws IOException on non-2xx response`() {
        server.enqueue(MockResponse().setResponseCode(400).setBody("bad metrics write request"))

        try {
            GrafanaCloudExporter.post(server.url("/write").toString(), null, "m f=1")
            fail("expected IOException on 400")
        } catch (e: IOException) {
            assertTrue(e.message!!.contains("HTTP 400"))
        }
    }

    // ------------------------------------------------------------------
    // Authorization header selection
    // ------------------------------------------------------------------

    @Test
    fun `username plus token becomes basic auth`() {
        val header = GrafanaCloudExporter.authorizationHeader("123456", "glc_token")
        assertTrue(header!!.startsWith("Basic "))
        // base64 of "123456:glc_token"
        assertEquals("MTIzNDU2OmdsY190b2tlbg==", header.removePrefix("Basic "))
    }

    @Test
    fun `token without username becomes bearer`() {
        assertEquals("Bearer glc_token", GrafanaCloudExporter.authorizationHeader("", "glc_token"))
    }

    @Test
    fun `no credentials means no header`() {
        assertNull(GrafanaCloudExporter.authorizationHeader("", ""))
        assertNull(GrafanaCloudExporter.authorizationHeader("123456", ""))
    }
}
