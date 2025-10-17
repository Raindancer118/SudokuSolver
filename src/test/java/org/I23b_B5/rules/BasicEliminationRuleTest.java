package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class BasicEliminationRuleTest {

    //simulieren des Grids
    @Mock
    private Grid mockGrid;

    //simulieren der Felder
    @Mock
    private Field solvedField, solvedField2, emptyField1, emptyField2;

    //zu testende Klasse
    @InjectMocks
    private BasicEliminationRule rule;
}
