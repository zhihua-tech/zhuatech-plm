/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
package cn.zhuatech.plm;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.*;
import java.time.LocalDate;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EngineeringWorkflowTests {
    @Autowired MockMvc mvc;
    @Autowired cn.zhuatech.plm.repository.ChangeRequestRepository orders;
    @Autowired cn.zhuatech.plm.repository.EngineeringRecordRepository audit;
    private final JsonMapper json=new JsonMapper();
    private String writer, reviewer, admin;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @BeforeEach void signIn() throws Exception {
        writer=login("engineer","engineer123");
        reviewer=login("reviewer","review123");
        admin=login("admin","admin123");
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    String login(String account,String secret) throws Exception {
        String response=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(Map.of("username",account,"password",secret))))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer "+json.readTree(response).get("data").get("token").asText();
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    Map<String,Object> request(){
        return new LinkedHashMap<>(Map.of("title","主控替代件切换","productCode","PRD-SV750",
            "changeType","设计变更","riskLevel","高","owner","现场联调","reason","停供替代方案",
            "dueDate",LocalDate.now().plusDays(5).toString()));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    Long create(String actor) throws Exception {
        String body=mvc.perform(post("/api/plm/changes").header("Authorization",actor)
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(request())))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.revision").value(0))
            .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("data").get("id").asLong();
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    ResultActions move(long id,String actor,String action,long version,String reason,String reference) throws Exception {
        return mvc.perform(patch("/api/plm/changes/"+id+"/advance").header("Authorization",actor)
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("action",action,
                "expectedRevision",version,"opinion",reason,"reference",reference))));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void submissionToVerificationRetainsSnapshots() throws Exception {
        var id=create(writer);
        move(id,writer,"SUBMIT",0,"样件验证已完成","").andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("评审中"));
        move(id,reviewer,"APPROVE",1,"符合替代规则","QA-020").andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("待实施"));
        move(id,writer,"IMPLEMENT",2,"完成试装","BOM_2_A").andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("验证中"));
        move(id,reviewer,"REJECT",3,"阻抗未达标","").andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("待实施"));
        move(id,writer,"IMPLEMENT",4,"重新打样","BOM_2_B").andExpect(status().isOk());
        move(id,reviewer,"VERIFY",5,"复测通过","QA-026").andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("已关闭"));
        mvc.perform(get("/api/plm/changes/"+id).header("Authorization",writer))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.events.length()").value(7))
            .andExpect(jsonPath("$.data.events[0].actor").value("reviewer"))
            .andExpect(jsonPath("$.data.events[0].reference").value("QA-026"))
            .andExpect(jsonPath("$.data.events[3].actor").value("engineer"))
            .andExpect(jsonPath("$.data.actions").isEmpty());
        move(id,admin,"SUBMIT",6,"重开","").andExpect(status().isForbidden());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void noSelfApprovalIncludingAdmin() throws Exception {
        var id=create(admin);
        move(id,admin,"SUBMIT",0,"测试提交","").andExpect(status().isOk());
        move(id,admin,"APPROVE",1,"自批","P-111").andExpect(status().isForbidden());
        move(id,reviewer,"APPROVE",1,"核查","").andExpect(status().isBadRequest());
        assertEquals(2,audit.findTop100ByChangeIdOrderByRevisionDesc(id).size());
        move(id,reviewer,"APPROVE",1,"核查通过","PPAP-122").andExpect(status().isOk());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void staleActionsReturn409AndNeverWriteExtraHistory() throws Exception {
        var id=create(writer);
        move(id,writer,"SUBMIT",0,"发起评审","").andExpect(status().isOk());
        move(id,writer,"SUBMIT",0,"重复点击","").andExpect(status().isConflict());
        move(id,reviewer,"RETURN",1,"补充说明","").andExpect(status().isOk());
        move(id,reviewer,"APPROVE",1,"旧页面批准","X-8").andExpect(status().isConflict());
        assertEquals(3,audit.findTop100ByChangeIdOrderByRevisionDesc(id).size());
        assertEquals("草稿",orders.findById(id).orElseThrow().getStatus());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void legacyEndpointCanNoLongerBypassTheReview() throws Exception {
        var id=create(writer);
        mvc.perform(patch("/api/plm/changes/"+id+"/advance").header("Authorization",writer))
            .andExpect(status().isBadRequest());
        move(id,writer,"APPROVE",0,"绕过","ANY").andExpect(status().isForbidden());
        move(id,reviewer,"SUBMIT",0,"代交","").andExpect(status().isForbidden());
        move(id,writer,"SUBMIT",0," ","").andExpect(status().isBadRequest());
        mvc.perform(post("/api/plm/changes").header("Authorization",reviewer)
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(request())))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/plm/changes/"+id)).andExpect(status().isUnauthorized());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void editingCreatesARecordOnlyForActualDifferences() throws Exception {
        var id=create(writer);
        var body=request();
        body.put("title","连接器选型更新");
        mvc.perform(put("/api/plm/changes/"+id+"?expectedRevision=0").header("Authorization",writer)
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.revision").value(1));
        mvc.perform(put("/api/plm/changes/"+id+"?expectedRevision=1").header("Authorization",writer)
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)))
            .andExpect(status().isBadRequest());
        var events=audit.findTop100ByChangeIdOrderByRevisionDesc(id);
        assertEquals("连接器选型更新",events.getFirst().getTitle());
        assertEquals("主控替代件切换",events.getLast().getTitle());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void foreignProductCodesAndOversizedFieldsFailBeforeInsert() throws Exception {
        long initial=orders.count();
        for(var invalid:List.of(Map.of("productCode","BAD-ITEM-001"),Map.of("changeType","x".repeat(21)),
            Map.of("title","A".repeat(141)),Map.of("owner","x".repeat(41)))) {
            var body=request();
            body.putAll(invalid);
            mvc.perform(post("/api/plm/changes").header("Authorization",writer).contentType(MediaType.APPLICATION_JSON)
                    .content(json.writeValueAsString(body))).andExpect(status().isBadRequest());
        }
        assertEquals(initial,orders.count());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test
    @Transactional(propagation=org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    void concurrentSubmissionWritesOnlyOneDecision() throws Exception {
        var id=create(writer);
        try {
        var barrier=new java.util.concurrent.CyclicBarrier(3);
        try(var threads=java.util.concurrent.Executors.newFixedThreadPool(3)){
            var results=new ArrayList<java.util.concurrent.Future<Integer>>();
            for(int i=0;i<3;i++)results.add(threads.submit(()->{
                barrier.await(12,java.util.concurrent.TimeUnit.SECONDS);
                return move(id,writer,"SUBMIT",0,"提交同一张变更","").andReturn().getResponse().getStatus();
            }));
            var statuses=new ArrayList<Integer>();
            for(var result:results)statuses.add(result.get(20,java.util.concurrent.TimeUnit.SECONDS));
            Collections.sort(statuses);
            assertEquals(List.of(200,409,409),statuses);
        }
        assertEquals(2,audit.findTop100ByChangeIdOrderByRevisionDesc(id).size());
        assertEquals(1,orders.findById(id).orElseThrow().getRevision());
        } finally {
            audit.deleteAll(audit.findTop100ByChangeIdOrderByRevisionDesc(id));
            orders.deleteById(id);
        }
    }
}
