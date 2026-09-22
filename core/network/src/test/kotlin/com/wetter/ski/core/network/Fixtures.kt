package com.wetter.ski.core.network

/** Loads JSON fixtures dumped from the web app (see `scripts/fixtures/dump-fixtures.mjs`). */
object Fixtures {
    fun json(name: String): String =
        checkNotNull(Fixtures::class.java.classLoader?.getResource("fixtures/$name.json")) {
            "fixture $name.json not found"
        }.readText()
}
