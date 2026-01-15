package br.com.fcoromoto.desafioglobo.service.usecase;

import br.com.fcoromoto.desafioglobo.model.assinatura.Assinatura;
import br.com.fcoromoto.desafioglobo.model.assinatura.StatusAssinatura;
import br.com.fcoromoto.desafioglobo.repository.AssinaturaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RenovacaoScheduler {

    private final AssinaturaRepository assinaturaRepository;
    private final RenovacaoProcessor renovacaoProcessor;

    // Executa diariamente às 01:00
    @Scheduled(cron = "0 0 1 * * *")
    public void executarRenovacoesDiarias() {
        log.info("Iniciando execução diária de renovações");

        var hoje = LocalDate.now();

        List<Assinatura> assinaturas = assinaturaRepository.findAllByStatusAndDataExpiracao(StatusAssinatura.ATIVA, hoje);

        log.info("Encontradas {} assinaturas para renovação (dataExpiracao={})", assinaturas.size(), hoje);

        for (var assinatura : assinaturas) {
            try {
                renovacaoProcessor.processarRenovacao(assinatura.getId());
            } catch (Exception e) {
                log.error("Erro ao processar renovação para assinatura {}: {}", assinatura.getId(), e.getMessage(), e);
            }
        }

        log.info("Execução diária de renovações finalizada");
    }
}
