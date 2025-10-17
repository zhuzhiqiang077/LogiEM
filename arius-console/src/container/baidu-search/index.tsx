/**
 * 百度搜索页面
 * @author LogiEM  
 * @date 2025-10-17
 */

import React, { useState, useEffect } from 'react';
import { Input, Spin, Empty, Card, Tag, List, message } from 'antd';
import { SearchOutlined, FireOutlined, ClockCircleOutlined } from '@ant-design/icons';
import { baiduSearchApi } from 'api/baidu-search';
import './index.less';

const { Search } = Input;

const BaiduSearchPage: React.FC = () => {
  const [keyword, setKeyword] = useState('');
  const [results, setResults] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [total, setTotal] = useState(0);
  const [history, setHistory] = useState<any[]>([]);
  const [hotKeywords, setHotKeywords] = useState<any[]>([]);
  const [currentPage, setCurrentPage] = useState(1);

  useEffect(() => {
    loadHistory();
    loadHotKeywords();
  }, []);

  const loadHistory = async () => {
    try {
      const res = await baiduSearchApi.getHistory(10);
      if (res?.success) {
        setHistory(res.data || []);
      }
    } catch (error) {
      console.error('加载历史失败', error);
    }
  };

  const loadHotKeywords = async () => {
    try {
      const res = await baiduSearchApi.getHotKeywords(10);
      if (res?.success) {
        setHotKeywords(res.data || []);
      }
    } catch (error) {
      console.error('加载热门关键词失败', error);
    }
  };

  const handleSearch = async (value: string, page: number = 1) => {
    if (!value?.trim()) {
      message.warning('请输入搜索关键词');
      return;
    }

    setLoading(true);
    try {
      const res = await baiduSearchApi.search({
        keyword: value.trim(),
        page,
        size: 10,
      });

      if (res?.success) {
        setResults(res.data?.bizData || []);
        setTotal(res.data?.pagination?.total || 0);
        setCurrentPage(page);
        loadHistory(); // 刷新历史
      } else {
        message.error(res?.message || '搜索失败');
      }
    } catch (error) {
      message.error('搜索异常');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  const handleClearHistory = async () => {
    try {
      const res = await baiduSearchApi.clearHistory();
      if (res?.success) {
        setHistory([]);
        message.success('清空成功');
      }
    } catch (error) {
      message.error('清空失败');
    }
  };

  const highlightKeyword = (text: string, kw: string) => {
    if (!kw || !text) return text;
    const regex = new RegExp(`(${kw})`, 'gi');
    return text.replace(regex, '<mark>$1</mark>');
  };

  const typeColorMap: Record<string, string> = {
    cluster: 'blue',
    template: 'green',
    index: 'orange',
    app: 'purple',
  };

  return (
    <div className="baidu-search-page">
      {/* 搜索框区域 */}
      <div className="search-header">
        <div className="search-logo">
          <h1>LogiEM 全局搜索</h1>
        </div>
        <div className="search-input-wrapper">
          <Search
            size="large"
            placeholder="搜索集群、模板、索引、应用..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            onSearch={(value) => handleSearch(value)}
            enterButton={<SearchOutlined />}
            style={{ width: 600 }}
          />
        </div>
      </div>

      <div className="search-content">
        <div className="content-main">
          {/* 搜索结果 */}
          {loading ? (
            <div className="loading-wrapper">
              <Spin size="large" tip="搜索中..." />
            </div>
          ) : results.length > 0 ? (
            <div className="search-results">
              <div className="result-header">
                找到 {total} 条结果
              </div>
              <List
                dataSource={results}
                renderItem={(item: any) => (
                  <Card className="result-item" hoverable>
                    <div className="result-header-row">
                      <Tag color={typeColorMap[item.resourceType]}>
                        {item.resourceType?.toUpperCase()}
                      </Tag>
                      <a href={item.url} target="_blank" rel="noopener noreferrer">
                        <h3
                          dangerouslySetInnerHTML={{
                            __html: highlightKeyword(item.title, keyword),
                          }}
                        />
                      </a>
                    </div>
                    <p
                      className="result-description"
                      dangerouslySetInnerHTML={{
                        __html: highlightKeyword(item.description || '', keyword),
                      }}
                    />
                    <div className="result-meta">
                      <span>ID: {item.resourceId}</span>
                      {item.createTime && (
                        <span className="ml-10">
                          创建时间: {new Date(item.createTime).toLocaleString()}
                        </span>
                      )}
                    </div>
                  </Card>
                )}
                pagination={{
                  current: currentPage,
                  pageSize: 10,
                  total,
                  onChange: (page) => handleSearch(keyword, page),
                  showTotal: (t) => `共 ${t} 条`,
                }}
              />
            </div>
          ) : keyword ? (
            <Empty description={`未找到与 "${keyword}" 相关的结果`} />
          ) : null}
        </div>

        {/* 右侧边栏 */}
        <div className="content-sidebar">
          {/* 热门搜索 */}
          <Card title={<><FireOutlined /> 热门搜索</>} size="small" className="sidebar-card">
            <div className="hot-keywords">
              {hotKeywords.map((item, index) => (
                <div
                  key={item.keyword}
                  className="hot-item"
                  onClick={() => {
                    setKeyword(item.keyword);
                    handleSearch(item.keyword);
                  }}
                >
                  <span className={`hot-rank ${index < 3 ? 'top-three' : ''}`}>
                    {index + 1}
                  </span>
                  <span className="hot-keyword">{item.keyword}</span>
                  <span className="hot-count">{item.searchCount}</span>
                </div>
              ))}
            </div>
          </Card>

          {/* 搜索历史 */}
          <Card
            title={<><ClockCircleOutlined /> 搜索历史</>}
            size="small"
            className="sidebar-card"
            extra={<a onClick={handleClearHistory}>清空</a>}
          >
            <div className="search-history">
              {history.map((item, index) => (
                <div
                  key={index}
                  className="history-item"
                  onClick={() => {
                    setKeyword(item.keyword);
                    handleSearch(item.keyword);
                  }}
                >
                  <span className="history-keyword">{item.keyword}</span>
                  <span className="history-count">{item.resultCount} 条</span>
                </div>
              ))}
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default BaiduSearchPage;
