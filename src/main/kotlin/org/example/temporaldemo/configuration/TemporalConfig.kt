package org.example.temporaldemo.configuration

import com.fasterxml.jackson.module.kotlin.KotlinModule
import io.temporal.common.converter.DataConverter
import io.temporal.common.converter.DefaultDataConverter
import io.temporal.common.converter.JacksonJsonPayloadConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TemporalConfig {

    @Bean
    fun dataConverter(): DataConverter {
        val objectMapper = JacksonJsonPayloadConverter.newDefaultObjectMapper()
            .registerModule(KotlinModule.Builder().build())

        return DefaultDataConverter.newDefaultInstance()
            .withPayloadConverterOverrides(JacksonJsonPayloadConverter(objectMapper))
    }
}
