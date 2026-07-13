package it.polito.wa2.g01.usermanagementservice.config

import it.polito.wa2.g01.usermanagementservice.dtos.UserNotificationEvent
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.annotation.EnableKafka
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.support.serializer.JsonDeserializer

@Configuration
@EnableKafka
class UserKafkaConfig {

    @Bean
    fun consumerFactory(): ConsumerFactory<String, UserNotificationEvent> {
        val props = mapOf(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to "kafka:9092",
            ConsumerConfig.GROUP_ID_CONFIG to "user-management-kafka",
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to JsonDeserializer::class.java,
            //JsonDeserializer.TRUSTED_PACKAGES to "*",
            //JsonDeserializer.USE_TYPE_INFO_HEADERS to false
        )

        val valueDeserializer = JsonDeserializer(UserNotificationEvent::class.java)
        valueDeserializer.setRemoveTypeHeaders(false)
        valueDeserializer.addTrustedPackages("*")
        valueDeserializer.setUseTypeMapperForKey(true)

        return DefaultKafkaConsumerFactory(
            props,
            StringDeserializer(),
            valueDeserializer
        )
    }

    @Bean
    fun kafkaListenerContainerFactory(): ConcurrentKafkaListenerContainerFactory<String, UserNotificationEvent> {
        val factory = ConcurrentKafkaListenerContainerFactory<String, UserNotificationEvent>()
        factory.consumerFactory = consumerFactory()
        return factory
    }
}