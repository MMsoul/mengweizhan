package com.mengweizhan.blog;

import com.mengweizhan.blog.entity.Blog;
import com.mengweizhan.blog.entity.Subject;
import com.mengweizhan.blog.entity.SubjectItem;
import com.mengweizhan.blog.repository.BlogRepository;
import com.mengweizhan.blog.repository.SubjectItemRepository;
import com.mengweizhan.blog.repository.SubjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 全站修复后端验证：搜索 keyword、专栏篇数、不存在资源 404、未登录写接口 401。
 * H2 内存库 + create-drop，不碰生产数据。
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:sitefix;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.token-store=memory"
})
class SiteFixVerificationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private BlogRepository blogs;
    @Autowired
    private SubjectRepository subjects;
    @Autowired
    private SubjectItemRepository items;

    private Blog b1;
    private Blog b2;

    @BeforeEach
    void seed() {
        items.deleteAll();
        subjects.deleteAll();
        blogs.deleteAll();

        b1 = new Blog();
        b1.uid = "uid-b1";
        b1.title = "MySQL 索引失效排查";
        b1.summary = "EXPLAIN 看着走了索引，查询还是慢";
        b1.content = "<p>索引相关内容</p>";
        b1.status = 1;
        b1.is_publish = 1;
        b1.blog_sort_uid = "sort-db";
        b1.tag_uids = "tag-mysql";
        b1 = blogs.save(b1);

        b2 = new Blog();
        b2.uid = "uid-b2";
        b2.title = "Redis 持久化机制";
        b2.summary = "RDB 与 AOF 对比";
        b2.content = "<p>正文里提到 MySQL 对比实验</p>";
        b2.status = 1;
        b2.is_publish = 1;
        b2.blog_sort_uid = "sort-db";
        b2.tag_uids = "tag-redis";
        b2 = blogs.save(b2);

        Blog b3 = new Blog();
        b3.uid = "uid-b3";
        b3.title = "Java 线程池入门";
        b3.summary = "线程池参数讲解";
        b3.content = "<p>线程池内容</p>";
        b3.status = 1;
        b3.is_publish = 1;
        b3.blog_sort_uid = "sort-java";
        b3.tag_uids = "tag-java";
        blogs.save(b3);

        Blog draft = new Blog();
        draft.uid = "uid-draft";
        draft.title = "MySQL 草稿未发布";
        draft.summary = "草稿摘要";
        draft.content = "<p>MySQL 草稿正文</p>";
        draft.status = 0;
        draft.is_publish = 0;
        draft.blog_sort_uid = "sort-db";
        draft.tag_uids = "tag-mysql";
        draft = blogs.save(draft);

        Subject s1 = new Subject();
        s1.uid = "subj-1";
        s1.subject_name = "数据库专栏";
        s1.summary = "数据库文章";
        s1.status = 1;
        s1.sort = 1;
        subjects.save(s1);

        Subject s2 = new Subject();
        s2.uid = "subj-2";
        s2.subject_name = "Java 专栏";
        s2.summary = "Java 文章";
        s2.status = 1;
        s2.sort = 2;
        subjects.save(s2);

        // s1: 2 篇已发布 + 1 篇草稿（草稿不应计入篇数）；s2: 1 篇已发布
        addItem("item-1", "subj-1", b1.uid, 1);
        addItem("item-2", "subj-1", b2.uid, 2);
        addItem("item-3", "subj-1", draft.uid, 3);
        addItem("item-4", "subj-2", "uid-b3", 1);
    }

    private void addItem(String uid, String subjectUid, String blogUid, int sort) {
        SubjectItem it = new SubjectItem();
        it.uid = uid;
        it.subject_uid = subjectUid;
        it.blog_uid = blogUid;
        it.sort = sort;
        items.save(it);
    }

    @Test
    void keywordFiltersByTitleSummaryAndContent() throws Exception {
        // MySQL 出现在 b1 标题、b2 正文；b3 不含、草稿不含在公开结果
        mvc.perform(get("/api/blogs").param("status", "1").param("keyword", "MySQL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.items[*].oid", containsInAnyOrder(b1.oid, b2.oid)));
    }

    @Test
    void excludeDailyFiltersInDatabaseBeforePaging() throws Exception {
        Blog daily = new Blog();
        daily.uid = "uid-daily";
        daily.title = "AI 日报 2026-12-25｜头条一；头条二";
        daily.summary = "日报摘要";
        daily.content = "<p>日报正文</p>";
        daily.status = 1;
        daily.is_publish = 1;
        daily.blog_sort_uid = "sort-db";
        daily.tag_uids = "tag-ai";
        blogs.save(daily);

        // 不排除时共 4 篇已发布；排除后 3 篇，且分页总数按排除后计
        mvc.perform(get("/api/blogs").param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(4)));
        mvc.perform(get("/api/blogs").param("status", "1").param("excludeDaily", "true")
                        .param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.items.length()", is(2)))
                .andExpect(jsonPath("$.items[*].title", not(hasItem(containsString("AI 日报")))));
    }

    @Test
    void keywordCombinedWithSortAndTag() throws Exception {
        mvc.perform(get("/api/blogs").param("status", "1").param("keyword", "MySQL").param("sortUid", "sort-db"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)));
        mvc.perform(get("/api/blogs").param("status", "1").param("keyword", "MySQL").param("tagUid", "tag-redis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.items[0].oid", is(b2.oid)));
    }

    @Test
    void noKeywordListsAllPublished() throws Exception {
        mvc.perform(get("/api/blogs").param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(3)));
        mvc.perform(get("/api/blogs").param("status", "1").param("keyword", "不存在的关键词"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(0)));
    }

    @Test
    void subjectsListReturnsItemsCount() throws Exception {
        mvc.perform(get("/api/subjects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.uid=='subj-1')].itemsCount", contains(2)))
                .andExpect(jsonPath("$[?(@.uid=='subj-2')].itemsCount", contains(1)));
    }

    @Test
    void missingResourcesReturn404() throws Exception {
        mvc.perform(get("/api/blogs/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/questions/1")).andExpect(status().isNotFound());
        mvc.perform(get("/api/questions/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/subjects/no-such-subject")).andExpect(status().isNotFound());
        // 已存在文章应为 200（对照）
        mvc.perform(get("/api/blogs/" + b1.oid)).andExpect(status().isOk());
    }

    @Test
    void unauthenticatedWritesAreRejected() throws Exception {
        mvc.perform(post("/api/admin/blogs").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/admin/blogs/" + b1.oid))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/admin/settings").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/admin/questions").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        // 写接口被拦截，未产生数据：文章数不变
        mvc.perform(get("/api/blogs").param("status", "1"))
                .andExpect(jsonPath("$.total", is(3)));
    }

    @Test
    void summaryAndNeighborsAndSubjectDetailWork() throws Exception {
        mvc.perform(get("/api/blogs/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.sort_counts['sort-db']", is(2)))
                .andExpect(jsonPath("$.sort_counts['sort-java']", is(1)))
                .andExpect(jsonPath("$.oids", hasSize(3)));

        mvc.perform(get("/api/blogs/" + b2.oid + "/neighbors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prev").exists())
                .andExpect(jsonPath("$.next").exists());

        mvc.perform(get("/api/subjects/subj-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject.uid", is("subj-1")))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[*].blog_oid", contains(b1.oid, b2.oid)));
    }
}

