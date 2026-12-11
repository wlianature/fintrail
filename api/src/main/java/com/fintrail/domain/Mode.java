package com.fintrail.domain;

/** 分析模式。
 *  通过不同的模式来减轻编排层的判断难度，通过模式参数知道用什么工具集、预算、输出schema*/
public enum Mode {

    /** 单只股票、一个报告期的标准分析。 关键：要全表 */
    STANDARD,

    /** 2 到 5 只同类股票的横向比较。 关键： 对齐口径 */
    COMPARE,

    /** 单只股票、跨报告期的多轮追问。 关键： 多轮记忆 */
    DEEP
}
