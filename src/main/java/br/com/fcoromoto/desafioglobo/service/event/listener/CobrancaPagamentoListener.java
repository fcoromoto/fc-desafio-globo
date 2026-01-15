package br.com.fcoromoto.desafioglobo.service.event.listener;

import br.com.fcoromoto.desafioglobo.configuration.RabbitConfig;
import br.com.fcoromoto.desafioglobo.event.CobrancaPagamentoCriadaEvent;
import br.com.fcoromoto.desafioglobo.event.EventType;
import br.com.fcoromoto.desafioglobo.service.usecase.CobrancaPagamentoService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import br.com.fcoromoto.desafioglobo.exception.CobrancaPagamentoAssinaturaNaoEncontradaException;
import br.com.fcoromoto.desafioglobo.exception.CobrancaPagamentoAssinaturaNaoAguardandoPagamentoException;
import br.com.fcoromoto.desafioglobo.exception.CobrancaPagamentoCobrancaNaoEncontradaException;
import br.com.fcoromoto.desafioglobo.exception.CobrancaPagamentoCobrancaNaoPendenteException;

@Slf4j
@RequiredArgsConstructor
@Component
public class CobrancaPagamentoListener {

    private final CobrancaPagamentoService cobrancaPagamentoService;

    @RabbitListener(queues = RabbitConfig.COBRANCA_QUEUE, ackMode = "MANUAL")
    public void onCobrancaPagamentoCriada(CobrancaPagamentoCriadaEvent event,
                                   Message message,
                                   Channel channel) {

        var tag = message.getMessageProperties().getDeliveryTag();
        var eventTypeEsperado = EventType.COBRANCA_PAGAMENTO_CRIADA.name();

        try{

            if (event == null) {
                log.warn("Mensagem nula recebida da fila {}.", RabbitConfig.COBRANCA_QUEUE);
                rejeitarMensagemEdescartar(channel, tag, "Mensagem nula recebida");
                return;
            }

            var eventType = event.getEventType();
            var eventId = event.getEventId();

            if (!eventTypeEsperado.equals(eventType)) {
                log.debug("Evento ignorado (tipo={}): eventId={}", eventType, eventId);
                rejeitarMensagemEdescartar(channel, tag,
                        "Tipo de evento esperado: " + eventTypeEsperado + ", recebido: " + eventType);
                return;
            }

            var assinaturaId = event.getAssinaturaId();
            var cobrancaId = event.getCobrancaId();
            cobrancaPagamentoService.executar(assinaturaId, cobrancaId);
            confirmarMensagem(channel, tag);

        }catch (CobrancaPagamentoAssinaturaNaoEncontradaException |
                CobrancaPagamentoAssinaturaNaoAguardandoPagamentoException |
                CobrancaPagamentoCobrancaNaoEncontradaException |
                CobrancaPagamentoCobrancaNaoPendenteException e) {

            rejeitarMensagemEdescartar(channel, tag, e.getMessage());

        }catch (Exception e){

            log.error("Erro ao processar evento CobrancaPagamentoCriadaEvent: {}", e.getMessage(), e);
            rejeitarMensagemEdescartar(channel, tag, e.getMessage());
        }

    }

    private void confirmarMensagem(Channel channel, long tag) {
        try {
            log.info("Confirmando mensagem com tag {}", tag);
            channel.basicAck(tag, false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void rejeitarMensagemEdescartar(Channel channel, long tag, String motivo) {
        try {
            log.info("Rejeitando e descartando mensagem com tag {}. Motivo: {}", tag, motivo);
            channel.basicNack(tag, false, false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void rejeitarMensagemEReenfileirar(Channel channel, long tag, String motivo){
        try {
            log.info("Rejeitando e reenfileirando mensagem com tag {}. Motivo: {}", tag, motivo);
            channel.basicNack(tag, false, true);
        } catch (IOException e) {
            log.error("Erro ao rejeitar e reenfileirar mensagem com tag {}: {}. Motivo: {}", tag, e.getMessage(), motivo, e);
        }
    }
}
