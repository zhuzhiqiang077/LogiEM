/**
 * 百度搜索API服务
 * @author LogiEM
 * @date 2025-10-17
 */

import fetch from 'lib/fetch';

const BASE_URL = '/v2/console/baidu';

export const baiduSearchApi = {
  /**
   * 全局搜索
   */
  search(params: any) {
    return fetch.post(`${BASE_URL}/search`, params);
  },

  /**
   * 获取搜索建议
   */
  getSuggestions(keyword: string, limit: number = 5) {
    return fetch.get(`${BASE_URL}/suggest`, { params: { keyword, limit } });
  },

  /**
   * 获取搜索历史
   */
  getHistory(limit: number = 10) {
    return fetch.get(`${BASE_URL}/history/list`, { params: { limit } });
  },

  /**
   * 清空搜索历史
   */
  clearHistory() {
    return fetch.delete(`${BASE_URL}/history/clear`);
  },

  /**
   * 获取热门关键词
   */
  getHotKeywords(limit: number = 10) {
    return fetch.get(`${BASE_URL}/hot/keywords`, { params: { limit } });
  },
};
