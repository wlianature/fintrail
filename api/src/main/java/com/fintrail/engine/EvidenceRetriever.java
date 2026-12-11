package com.fintrail.engine;

import com.fintrail.domain.ReportedFigure;
import com.fintrail.domain.ResearchTask;
import java.util.List;

/**
 * 取候选事实。
 *
 * <p>实现可以是 Milvus 加 Mongo，也可以是内存里的固定数据。编排层只认这个接口，
 * 所以写流程的时候不需要先把向量库搭起来。
 */
public interface EvidenceRetriever {

    /**
     * @return 候选事实，可能是空列表；空表示证据不足，不是"没有这条业务"
     */
    List<ReportedFigure> retrieve(ResearchTask task);
}
