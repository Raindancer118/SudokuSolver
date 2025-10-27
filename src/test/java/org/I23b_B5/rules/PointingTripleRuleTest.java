package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.AdditionalMatchers.not;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.never;
@ExtendWith(MockitoExtension.class)
public class PointingTripleRuleTest {


    @Mock
    private Grid mockGrid;

    @Mock
    private Field field1, field2, field3,  field4;

    @InjectMocks
    PointingTripleRule rule;


    @Test
    public void apply_WhenPointingTripleExistInColumn_ShouldRemoveOthers(){
        //All fields are in Column 0 with two of them in the same 9 block and all have candidate 4
        //Setup field1
        lenient().when(field1.getValue()).thenReturn(0);
        lenient().when(field1.getRow()).thenReturn(0);
        lenient().when(field1.getColumn()).thenReturn(0);
        lenient().when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1,4,7)));

        //Setup field2
        lenient().when(field2.getValue()).thenReturn(0);
        lenient().when(field2.getRow()).thenReturn(1);
        lenient().when(field2.getColumn()).thenReturn(0);
        lenient().when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,8)));

        //Setup field3
        lenient().when(field3.getValue()).thenReturn(0);
        lenient().when(field3.getRow()).thenReturn(2);
        lenient().when(field3.getColumn()).thenReturn(0);
        lenient().when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,6)));

        //Setup field3
        lenient().when(field4.getValue()).thenReturn(0);
        lenient().when(field4.getRow()).thenReturn(6);
        lenient().when(field4.getColumn()).thenReturn(0);
        lenient().when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(3,4,7,8)));
        lenient().when(field4.removeCandidate(4)).thenReturn(true);

        //setup mockGrid
        //getNineBox setup
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2,  field3});
        lenient().when(mockGrid.getNineBox(6)).thenReturn(new Field[]{field4});

        for (int i = 0; i <9; i++){
            if (i != 0 && i != 6){
                lenient().when(mockGrid.getNineBox(i)).thenReturn(new Field[]{});
            }
        }

        //getColumn setup
        lenient().when(mockGrid.getColumn(0)).thenReturn(new Field[]{field1, field2, field3, field4});
        lenient().when(mockGrid.getColumn(not(eq(0)))).thenReturn(new Field[]{});

        //getRow setup
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{field1});
        lenient().when(mockGrid.getRow(1)).thenReturn(new Field[]{field2});
        lenient().when(mockGrid.getRow(2)).thenReturn(new Field[]{field3});
        lenient().when(mockGrid.getRow(6)).thenReturn(new Field[]{field4});
        for (int i = 0; i <9; i++){
            if (i != 0 && i != 6 && i != 1 && i != 2){
                lenient().when(mockGrid.getRow(i)).thenReturn(new Field[]{});
            }
        }



        //Testing
        int changes = rule.apply(mockGrid);

        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());
        verify(field4).removeCandidate(4);

        assertEquals(1, changes);

    }


    @Test
    public void apply_WhenPointingTripleExistInRow_ShouldRemoveOthers(){
        //All fields are in Row 0 with two of them in the same 9 block and all have candidate 4
        //Setup field1
        lenient().when(field1.getValue()).thenReturn(0);
        lenient().when(field1.getRow()).thenReturn(0);
        lenient().when(field1.getColumn()).thenReturn(0);
        lenient().when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1,4,7)));

        //Setup field2
        lenient().when(field2.getValue()).thenReturn(0);
        lenient().when(field2.getRow()).thenReturn(0);
        lenient().when(field2.getColumn()).thenReturn(1);
        lenient().when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,8)));

        //Setup field3
        lenient().when(field3.getValue()).thenReturn(0);
        lenient().when(field3.getRow()).thenReturn(0);
        lenient().when(field3.getColumn()).thenReturn(2);
        lenient().when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,6)));

        //Setup field4
        lenient().when(field4.getValue()).thenReturn(0);
        lenient().when(field4.getRow()).thenReturn(0);
        lenient().when(field4.getColumn()).thenReturn(5);
        lenient().when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(3,4,7,8)));
        lenient().when(field4.removeCandidate(4)).thenReturn(true);

        //setup mockGrid
        //getNineBox setup
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2, field3});
        lenient().when(mockGrid.getNineBox(2)).thenReturn(new Field[]{field4});

        for (int i = 0; i <9; i++){
            if (i != 0 && i != 2){
                lenient().when(mockGrid.getNineBox(i)).thenReturn(new Field[]{});
            }
        }

        //getColumn setup
        lenient().when(mockGrid.getColumn(0)).thenReturn(new Field[]{field1});
        lenient().when(mockGrid.getColumn(1)).thenReturn(new Field[]{field2});
        lenient().when(mockGrid.getColumn(2)).thenReturn(new Field[]{field3});
        lenient().when(mockGrid.getColumn(5)).thenReturn(new Field[]{field4});
        for (int i = 0; i <9; i++){
            if (i != 0 && i != 5 && i != 1  && i != 2){
                lenient().when(mockGrid.getColumn(i)).thenReturn(new Field[]{});
            }
        }


        //getRow setup
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4});
        lenient().when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});


        //Testing
        int changes = rule.apply(mockGrid);

        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());
        verify(field4).removeCandidate(4);

        assertEquals(1, changes);

    }





    @Test
    public void apply_WhenNoPointingTripleExist_ShouldDoNothing(){
        //field1, field2 and field3 are in the same 9 block but neither in the same row nor in the same column
        //Setup field1
        lenient().when(field1.getValue()).thenReturn(0);
        lenient().when(field1.getRow()).thenReturn(0);
        lenient().when(field1.getColumn()).thenReturn(2);
        lenient().when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1,4,7)));

        //Setup field2
        lenient().when(field2.getValue()).thenReturn(0);
        lenient().when(field2.getRow()).thenReturn(1);
        lenient().when(field2.getColumn()).thenReturn(0);
        lenient().when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,8)));

        //Setup field3
        lenient().when(field3.getValue()).thenReturn(0);
        lenient().when(field3.getRow()).thenReturn(1);
        lenient().when(field3.getColumn()).thenReturn(1);
        lenient().when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(2,4,6)));

        //Setup field4
        lenient().when(field4.getValue()).thenReturn(0);
        lenient().when(field4.getRow()).thenReturn(6);
        lenient().when(field4.getColumn()).thenReturn(0);
        lenient().when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(3,4,7,8)));


        //setup mockGrid
        //getNineBox setup
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2, field3});
        lenient().when(mockGrid.getNineBox(6)).thenReturn(new Field[]{field4});

        for (int i = 0; i <9; i++){
            if (i != 0 && i != 6){
                lenient().when(mockGrid.getNineBox(i)).thenReturn(new Field[]{});
            }
        }

        //getColumn setup
        lenient().when(mockGrid.getColumn(0)).thenReturn(new Field[]{ field2, field4});
        lenient().when(mockGrid.getColumn(1)).thenReturn(new Field[]{ field3});
        lenient().when(mockGrid.getColumn(2)).thenReturn(new Field[]{ field1});

        for (int i = 0; i <9; i++){
            if (i != 0 && i != 2 && i != 1){
                lenient().when(mockGrid.getColumn(i)).thenReturn(new Field[]{});
            }
        }

        //getRow setup
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{field1});
        lenient().when(mockGrid.getRow(1)).thenReturn(new Field[]{field2, field3});
        lenient().when(mockGrid.getRow(6)).thenReturn(new Field[]{field4});
        for (int i = 0; i <9; i++){
            if (i != 0 && i != 6 && i != 1){
                lenient().when(mockGrid.getRow(i)).thenReturn(new Field[]{});
            }
        }


        //Testing
        int changes = rule.apply(mockGrid);

        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());
        verify(field4, never()).removeCandidate(anyInt());

        assertEquals(0, changes);

    }






}
