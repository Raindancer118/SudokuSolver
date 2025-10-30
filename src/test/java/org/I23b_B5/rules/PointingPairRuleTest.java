package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.AdditionalMatchers.not;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PointingPairRuleTest {


    @Mock
    private Grid mockGrid;

    @Mock
    private Field field1, field2, field3;

    @Mock
    private Stats mockStats;
    
    @InjectMocks
    PointingPairRule rule;


    @Test
    public void apply_WhenPointingPairExistInColumn_ShouldRemoveOthers(){
        //All fields are in Column 0 with two of them in the same 9 block and all have candidate 4
        //Setup field1
        when(field1.getRow()).thenReturn(0);
        when(field1.getColumn()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1,4,7)));

        //Setup field2
        when(field2.getRow()).thenReturn(1);
        when(field2.getColumn()).thenReturn(0);
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,8)));

        //Setup field3
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(3,4,7,8)));
        when(field3.removeCandidate(4)).thenReturn(true);

        //setup mockGrid
        //getNineBox setup
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2});
        when(mockGrid.getNineBox(6)).thenReturn(new Field[]{field3});

        for (int i = 0; i <9; i++){
            if (i != 0 && i != 6){
                when(mockGrid.getNineBox(i)).thenReturn(new Field[]{});
            }
        }

        //getColumn setup
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{field1, field2, field3});


        //Testing
        int changes = rule.apply(mockGrid,mockStats);

        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3).removeCandidate(4);
        verify(mockStats).addRuleCount(1);

        assertEquals(1, changes);

    }


    @Test
    public void apply_WhenPointingPairExistInRow_ShouldRemoveOthers(){
        //All fields are in Row 0 with two of them in the same 9 block and all have candidate 4
        //Setup field1
        when(field1.getRow()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1,4,7)));

        //Setup field2
        when(field2.getRow()).thenReturn(0);
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,8)));

        //Setup field3
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(3,4,7,8)));
        when(field3.removeCandidate(4)).thenReturn(true);

        //setup mockGrid
        //getNineBox setup
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2});
        when(mockGrid.getNineBox(2)).thenReturn(new Field[]{field3});

        for (int i = 0; i <9; i++){
            if (i != 0 && i != 2){
                when(mockGrid.getNineBox(i)).thenReturn(new Field[]{});
            }
        }


        //getRow setup
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3});


        //Testing
        int changes = rule.apply(mockGrid,mockStats);

        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3).removeCandidate(4);

        assertEquals(1, changes);

    }





    @Test
    public void apply_WhenNoPointingPairExist_ShouldDoNothing(){
        //field1 and field2 are in the same 9 block but neither in the same row nor in the same column
        //Setup field1
        when(field1.getRow()).thenReturn(0);
        when(field1.getColumn()).thenReturn(2);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1,4,7)));

        //Setup field2
        when(field2.getRow()).thenReturn(1);
        when(field2.getColumn()).thenReturn(0);
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,8)));

        //Setup field3
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(3,4,7,8)));


        //setup mockGrid
        //getNineBox setup
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2});
        when(mockGrid.getNineBox(6)).thenReturn(new Field[]{field3});

        for (int i = 0; i <9; i++){
            if (i != 0 && i != 6){
                when(mockGrid.getNineBox(i)).thenReturn(new Field[]{});
            }
        }



        //Testing
        int changes = rule.apply(mockGrid,mockStats);

        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());

        assertEquals(0, changes);

    }


}
