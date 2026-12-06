package com.test.springbootmall;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:member-api;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class MemberApiTests {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registersRenamesAndDeletesMember() throws Exception {
        String registration = "{\"userName\":\"Test member\",\"phoneNumber\":\"0911111222\",\"password\":\"TestPass123!\"}";
        String created = mvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName").value("Test member"))
                .andExpect(jsonPath("$.phoneNumber").value("0911111222"))
                .andExpect(jsonPath("$.createTime").isString())
                .andExpect(jsonPath("$.editTime").value(nullValue()))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath())
                .andReturn().getResponse().getContentAsString();
        String memberPath = "/members/" + objectMapper.readTree(created).get("userId").asInt();

        mvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isConflict());
        mvc.perform(get("/login").param("phone_Number", "0911111222").param("password", "TestPass123!"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.massageStatus").value("success"));
        mvc.perform(get("/getUserData").param("phone_Number", "0911111222"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("Test member"))
                .andExpect(jsonPath("$.phoneNumber").value("0911111222"))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());
        mvc.perform(get("/getUserDataByHibernateGet/{phoneNumber}", "0911111222"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("Test member"))
                .andExpect(jsonPath("$.phoneNumber").value("0911111222"))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());
        mvc.perform(post(memberPath).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\":\"Renamed member\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("Renamed member"))
                .andExpect(jsonPath("$.phoneNumber").value("0911111222"))
                .andExpect(jsonPath("$.editTime").isString())
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());
        mvc.perform(delete(memberPath)).andExpect(status().isNoContent());
        mvc.perform(delete(memberPath)).andExpect(status().isNotFound());
    }
}
