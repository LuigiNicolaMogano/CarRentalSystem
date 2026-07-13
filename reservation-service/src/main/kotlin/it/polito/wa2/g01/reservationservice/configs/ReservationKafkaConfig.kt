package it.polito.wa2.g01.reservationservice.configs

import it.polito.wa2.g01.reservationservice.dtos.AnalyticsEventDTO
import it.polito.wa2.g01.reservationservice.dtos.UserNotificationEvent
import it.polito.wa2.g01.reservationservice.dtos.VehicleReassignmentEvent
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.apache.kafka.common.serialization.StringSerializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.annotation.EnableKafka
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.core.*
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer
import org.springframework.kafka.support.serializer.JsonDeserializer
import org.springframework.kafka.support.serializer.JsonSerializer

@Configuration
@EnableKafka
class ReservationKafkaConfig {

    private fun commonJsonConsumerProps(groupId: String, valueType: Class<*>): Map<String, Any> {
        return mapOf(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to "kafka:9092",
            ConsumerConfig.GROUP_ID_CONFIG to groupId,
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to ErrorHandlingDeserializer::class.java,
            ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS to JsonDeserializer::class.java.name,
            JsonDeserializer.TRUSTED_PACKAGES to "*",
            JsonDeserializer.USE_TYPE_INFO_HEADERS to false,
            JsonDeserializer.VALUE_DEFAULT_TYPE to valueType.name,
            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG to "earliest",
            ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG to false
        )
    }

    private fun <T> kafkaListenerContainerFactory(
        consumerFactory: ConsumerFactory<String, T>
    ): ConcurrentKafkaListenerContainerFactory<String, T> {
        val factory = ConcurrentKafkaListenerContainerFactory<String, T>()
        factory.consumerFactory = consumerFactory
        factory.containerProperties.ackMode =
            org.springframework.kafka.listener.ContainerProperties.AckMode.MANUAL_IMMEDIATE
        factory.setCommonErrorHandler(DefaultErrorHandler())
        return factory
    }

    // ---------------- String Consumer (generic) ----------------
    @Bean
    fun stringConsumerFactory(): ConsumerFactory<String, String> {
        val props = mapOf(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to "kafka:9092",
            ConsumerConfig.GROUP_ID_CONFIG to "reservation-kafka",
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to ErrorHandlingDeserializer::class.java,
            ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS to StringDeserializer::class.java.name
        )
        return DefaultKafkaConsumerFactory(props)
    }

    @Bean
    fun stringKafkaListenerContainerFactory(): ConcurrentKafkaListenerContainerFactory<String, String> =
        kafkaListenerContainerFactory(stringConsumerFactory())

    // ---------------- VehicleReassignmentEvent ----------------
    @Bean
    fun vehicleReassignmentConsumerFactory(): ConsumerFactory<String, VehicleReassignmentEvent> =
        DefaultKafkaConsumerFactory(commonJsonConsumerProps("reservation-kafka", VehicleReassignmentEvent::class.java))

    @Bean
    fun vehicleReassignmentKafkaListenerContainerFactory(): ConcurrentKafkaListenerContainerFactory<String, VehicleReassignmentEvent> =
        kafkaListenerContainerFactory(vehicleReassignmentConsumerFactory())

    // ---------------- UserNotificationEvent ----------------
    @Bean
    fun userNotificationConsumerFactory(): ConsumerFactory<String, UserNotificationEvent> =
        DefaultKafkaConsumerFactory(commonJsonConsumerProps("notification-service", UserNotificationEvent::class.java))

    @Bean
    fun userNotificationKafkaListenerContainerFactory(): ConcurrentKafkaListenerContainerFactory<String, UserNotificationEvent> =
        kafkaListenerContainerFactory(userNotificationConsumerFactory())

    @Bean
    fun userNotificationProducerFactory(): ProducerFactory<String, UserNotificationEvent> {
        val props = mapOf(
            ProducerConfig.BOOTSTRAP_SERVERS_CONFIG to "kafka:9092",
            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG to StringSerializer::class.java,
            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG to JsonSerializer::class.java
        )
        return DefaultKafkaProducerFactory(props)
    }

    @Bean
    fun userNotificationKafkaTemplate(): KafkaTemplate<String, UserNotificationEvent> =
        KafkaTemplate(userNotificationProducerFactory())

    // ---------------- AnalyticsEventDTO Producer ----------------
    @Bean
    fun analyticsProducerFactory(): ProducerFactory<String, AnalyticsEventDTO> {
        val props = mapOf(
            ProducerConfig.BOOTSTRAP_SERVERS_CONFIG to "kafka:9092",
            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG to StringSerializer::class.java,
            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG to JsonSerializer::class.java
        )
        return DefaultKafkaProducerFactory(props)
    }

    @Bean
    fun analyticsKafkaTemplate(): KafkaTemplate<String, AnalyticsEventDTO> =
        KafkaTemplate(analyticsProducerFactory())
}
