package com.atguigu.java.ai.langchain4j;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
public class EmbeddingTest {

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private EmbeddingStore embeddingStore;
    /**
    * 将文本转换成向量， 然后存储到pinecone中
    * *
    参考：
    * https://docs.langchain4j.dev/tutorials/embedding-stores
    */
    @Test
    public void testPineconeEmbeded() {
        //将文本转换成向量
        TextSegment segment1 = TextSegment.from("我喜欢羽毛球");
        Embedding embedding1 = embeddingModel.embed(segment1).content();
        //存入向量数据库
        embeddingStore.add(embedding1, segment1);
        TextSegment segment2 = TextSegment.from("今天天气很好");
        Embedding embedding2 = embeddingModel.embed(segment2).content();
        embeddingStore.add(embedding2, segment2);
    }

    /**
    * Pinecone-相似度匹配
    */
    @Test
    public void embeddingSearch() {
        //提问， 并将问题转成向量数据
        Embedding queryEmbedding = embeddingModel.embed("你最喜欢的运动是什么？ ").content();
        //创建搜索请求对象
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
        .queryEmbedding(queryEmbedding)
        .maxResults(1) //匹配最相似的一条记录
        //.minScore(0.8)
        .build();
        //根据搜索请求 searchRequest 在向量存储中进行相似度搜索
        EmbeddingSearchResult<TextSegment> searchResult =
        embeddingStore.search(searchRequest);
        //searchResult.matches()： 获取搜索结果中的匹配项列表。
        //.get(0)： 从匹配项列表中获取第一个匹配项
        EmbeddingMatch<TextSegment> embeddingMatch = searchResult.matches().get(0);
        //获取匹配项的相似度得分
        System.out.println(embeddingMatch.score()); // 0.8144288515898701
        //返回文本结果
        System.out.println(embeddingMatch.embedded().text());
    }

    @Test
    public void testUploadKnowledgeLibrary() {
        //使用FileSystemDocumentLoader读取指定目录下的知识库文档
        //并使用默认的文档解析器对文档进行解析
        Document document1 = FileSystemDocumentLoader.loadDocument("E:/BaiduNetdiskDownload/大模型/data/病开销预算知识库.md");
        Document document2 = FileSystemDocumentLoader.loadDocument("E:/BaiduNetdiskDownload/大模型/data/病情趋势预测与复诊建议知识库.md");
        Document document3 = FileSystemDocumentLoader.loadDocument("E:/BaiduNetdiskDownload/大模型/data/烧伤科科室常用药品知识库.md");
        Document document4 = FileSystemDocumentLoader.loadDocument("E:/BaiduNetdiskDownload/大模型/data/神经科常用药品知识库.md");
        Document document5 = FileSystemDocumentLoader.loadDocument("E:/BaiduNetdiskDownload/大模型/data/西安三甲医院知识库.md");
        Document document6 = FileSystemDocumentLoader.loadDocument("E:/BaiduNetdiskDownload/大模型/data/心血管科常用药品知识库.md");
        Document document7 = FileSystemDocumentLoader.loadDocument("E:/BaiduNetdiskDownload/大模型/data/治疗建议与路径规划知识库.md");
        List<Document> documents = Arrays.asList(document1, document2, document3, document4, document5, document6, document7);
        //文本向量化并存入向量数据库： 将每个片段进行向量化， 得到一个嵌入向量
        EmbeddingStoreIngestor
        .builder()
        .embeddingStore(embeddingStore)
        .embeddingModel(embeddingModel)
        .build()
        .ingest(documents);
    }
}
