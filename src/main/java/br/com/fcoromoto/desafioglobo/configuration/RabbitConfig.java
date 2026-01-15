package br.com.fcoromoto.desafioglobo.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;

import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Nomes padronizados (evita "string solta" espalhada)
    public static final String EXCHANGE = "desafio.exchange";
    public static final String QUEUE = "desafio.queue";
    public static final String ROUTING_KEY = "desafio.event";

    // Fila e routing key separados para eventos de teste/demo
    public static final String TEST_QUEUE = "desafio.test.queue";
    public static final String TEST_ROUTING_KEY = "desafio.test.event";

    // Fila para cobrança
    public static final String COBRANCA_QUEUE = "desafio.cobranca.queue";
    public static final String COBRANCA_ROUTING_KEY = "desafio.cobranca.event";

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue queue() {
        return new Queue(QUEUE, true);
    }

    // fila dedicada para eventos de teste / demo
    @Bean
    public Queue testQueue() {
        return new Queue(TEST_QUEUE, true);
    }

    // nova fila de cobrança
    @Bean
    public Queue cobrancaQueue() {
        return new Queue(COBRANCA_QUEUE, true);
    }

    @Bean
    public Binding binding(Queue queue, DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY);
    }

    // binding para a fila de teste
    @Bean
    public Binding testBinding(Queue testQueue, DirectExchange exchange) {
        return BindingBuilder.bind(testQueue).to(exchange).with(TEST_ROUTING_KEY);
    }

    // binding para a fila de cobrança
    @Bean
    public Binding cobrancaBinding(Queue cobrancaQueue, DirectExchange exchange) {
        return BindingBuilder.bind(cobrancaQueue).to(exchange).with(COBRANCA_ROUTING_KEY);
    }

    @Bean
    public ObjectMapper rabbitObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        // Eu recomendo fortemente este formato (ISO-8601), não timestamp numérico.
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return mapper;
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper rabbitObjectMapper) {
        return new Jackson2JsonMessageConverter(rabbitObjectMapper);
    }

    /**
     * Força o RabbitTemplate a usar JSON e habilita "mandatory" para returns.
     */
    @Bean
    public RabbitTemplate rabbitTemplate(CachingConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        template.setMandatory(true); // para publisher-returns funcionar
        return template;
    }
}
