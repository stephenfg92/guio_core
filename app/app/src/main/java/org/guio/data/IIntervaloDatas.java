package org.guio.data;

import java.time.LocalDate;
import java.util.Optional;

public sealed interface IIntervaloDatas 
permits RIntervaloDatasFechado, RIntervaloDatasAberto {

static Optional<IIntervaloDatas> criar(LocalDate dataInicio, LocalDate dataFim) {
    if (dataInicio == null) {
        return Optional.empty();
    }
    
    if (dataFim != null) {
        return Optional.of(new RIntervaloDatasFechado(dataInicio, dataFim));
    } else {
        return Optional.of(new RIntervaloDatasAberto(dataInicio));
    }
}
}