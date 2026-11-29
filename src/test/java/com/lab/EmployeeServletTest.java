package com.lab;

import org.junit.Test;
import static org.junit.Assert.*;

public class EmployeeServletTest {

    @Test
    public void testServletCreation() {
        EmployeeServlet servlet = new EmployeeServlet();
        assertNotNull(servlet);
    }
}
