package com.example.ucs067.studentmanagement;

import com.example.ucs067.studentmanagement.config.SecurityConfig;
import com.example.ucs067.studentmanagement.controller.StudentController;
import com.example.ucs067.studentmanagement.exception.GlobalExceptionHandler;
import com.example.ucs067.studentmanagement.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = StudentController.class,
        properties = {
                "spring.security.user.name=admin",
                "spring.security.user.password=admin123"
        }
)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class StudentManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void helloEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, Spring Boot!"));
    }

    @Test
    void studentsEndpointRejectsRequestsWithoutLogin() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentsEndpointWorksWithCorrectLogin() throws Exception {
        when(studentService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/students").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void studentsEndpointRejectsWrongPassword() throws Exception {
        mockMvc.perform(get("/students").with(httpBasic("admin", "wrong123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidStudentDataReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/students")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":10,\"name\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Student name is required"))
                .andExpect(jsonPath("$.email").value("Please provide a valid email address"));
    }
}
