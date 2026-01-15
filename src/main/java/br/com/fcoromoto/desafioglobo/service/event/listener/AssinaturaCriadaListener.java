package br.com.fcoromoto.desafioglobo.service.event.listener;

import br.com.fcoromoto.desafioglobo.configuration.RabbitConfig;
import br.com.fcoromoto.desafioglobo.event.AssinaturaCriadaEvent;
import br.com.fcoromoto.desafioglobo.event.EventType;
import br.com.fcoromoto.desafioglobo.repository.AssinaturaRepository;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
@Component
public class AssinaturaCriadaListener {
    
    private final AssinaturaRepository assinaturaRepository;

    @RabbitListener(queues = RabbitConfig.QUEUE, ackMode = "MANUAL")
    public void onAssinaturaCriada(AssinaturaCriadaEvent event,
                                   Message message,
                                   Channel channel) {
        long tag = message.getMessageProperties().getDeliveryTag();

        try {
            if (event == null) {
                log.warn("Mensagem nula recebida da fila {}.", RabbitConfig.QUEUE);
                rejeitarMensagemEdescartar(channel, tag);
                return;
            }

            var eventType = event.getEventType();
            var eventId = event.getEventId();
            var assinaturaId = event.getAssinaturaId();
            var occurredAt = event.getOccurredAt();
            var assinatura = assinaturaRepository.findById(assinaturaId).orElse(null);

            if (!EventType.ASSINATURA_CRIADA.name().equals(eventType)) {
                log.debug("Evento ignorado (tipo={}): eventId={}", eventType, eventId);
                rejeitarMensagemEdescartar(channel, tag);
                return;
            }

            if(assinaturaRepository.findById(assinaturaId).isEmpty()) {

               log.info("Assinatura já processada: assinaturaId={}", assinaturaId);

            }

            log.info("Evento ASSINATURA_CRIADA recebido: eventId={} assinaturaId={} occurredAt={}",
                    eventId, assinaturaId, occurredAt);
            //confirmarMensagem(channel, tag);
            rejeitarMensagemEdescartar(channel, tag);

        } catch (Exception e) {
            boolean requeue = deveReenfileirar(e);
            log.error("Falha ao processar mensagem (requeue={}): {}", requeue, e.getMessage(), e);

            if(requeue){
                rejeitarMensagemEReenfileirar(channel, tag);
            }
        }
    }

    private boolean deveReenfileirar(Exception e) {
        String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        return (msg.contains("timeout") || msg.contains("temporar") || msg.contains("connection"));
    }

    private void confirmarMensagem(Channel channel, long tag) {
        try {
            log.info("Confirmando mensagem com tag {}", tag);
            channel.basicAck(tag, false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void rejeitarMensagemEdescartar(Channel channel, long tag) {

        try {
            log.info("Rejeitando e descartando mensagem com tag {}", tag);
            channel.basicNack(tag, false, false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void rejeitarMensagemEReenfileirar(Channel channel, long tag){
        try {
            log.info("Rejeitando e reenfileirando mensagem com tag {}", tag);
            channel.basicNack(tag, false, true);
        } catch (IOException e) {
            log.error("Erro ao rejeitar e reenfileirar mensagem com tag {}: {}", tag, e.getMessage(), e);
        }
    }

}

