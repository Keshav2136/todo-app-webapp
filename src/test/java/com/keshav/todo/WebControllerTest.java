package com.keshav.todo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class WebControllerTest {
    @Autowired MockMvc mvc;

    @Test void homeRendersDashboard() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
           .andExpect(content().string(containsString("Todo App")))
           .andExpect(content().string(containsString("Add a todo")));
    }
    @Test void formCreatesTodoAndApiStillWorks() throws Exception {
        mvc.perform(post("/todos").param("title", "Web UI todo xyz").param("priority", "HIGH"))
           .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
        mvc.perform(get("/").param("q", "Web UI todo xyz")).andExpect(status().isOk())
           .andExpect(content().string(containsString("Web UI todo xyz")));
        mvc.perform(get("/api/todos").param("q", "Web UI todo xyz")).andExpect(status().isOk())
           .andExpect(content().string(containsString("Web UI todo xyz")));
        mvc.perform(get("/healthz")).andExpect(status().isOk());
    }
}
