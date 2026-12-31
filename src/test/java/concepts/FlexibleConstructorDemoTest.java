package concepts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class FlexibleConstructorDemoTest {

    @Test
    public void fieldIsReadyOnlyWhenSetBeforeSuper() {
        assertEquals("name is null", new FlexibleConstructorDemo.OldStyle("ann").label);
        assertEquals("name is ann", new FlexibleConstructorDemo.NewStyle("ann").label);
        assertThrows(IllegalArgumentException.class, () -> new FlexibleConstructorDemo.NewStyle(" "));
    }
}
