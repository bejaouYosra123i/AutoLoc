package tn.esprit.autoloc.io;

import lombok.RequiredArgsConstructor;
import lombok.experimental.Delegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequiredArgsConstructor
public class ConsoleRapportWriter implements RapportWriter {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsoleRapportWriter.class);

    @Delegate
    private final RapportWriter delegate;

    @Override
    public void entete(String texte) {
        LOGGER.info("{}", texte);
    }
}