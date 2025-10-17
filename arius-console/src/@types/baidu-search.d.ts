/**
 * 百度搜索模块类型定义
 * @author LogiEM
 * @date 2025-10-17
 */

export interface SearchResult {
  resourceType: 'cluster' | 'template' | 'index' | 'app';
  resourceId: string;
  title: string;
  description: string;
  highlight: string;
  url: string;
  createTime: number;
  relevanceScore?: number;
}

export interface SearchRequest {
  keyword: string;
  resourceTypes?: string[];
  page?: number;
  size?: number;
}

export interface SearchHistory {
  keyword: string;
  searchTime: number;
  resultCount: number;
}

export interface HotKeyword {
  keyword: string;
  searchCount: number;
  trend: 'up' | 'down' | 'stable';
}

export interface PaginationResult<T> {
  bizData: T[];
  pagination: {
    current: number;
    pageSize: number;
    total: number;
  };
}
