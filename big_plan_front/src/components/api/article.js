import request from '@/components/utils/request.js';
import {useTokenStore} from "@/stores/token.js";

// 查询分类列表
export const categoryListService = () => {
    //获取token状态
    const tokenStore = useTokenStore()
    //通过请求头Authorization携带token
    return request.get('/category', { headers: { 'Authorization': tokenStore.token } })
};

// 添加分类
export const categoryAddService = data => {
    return request.post('/category', data);
};

// 修改分类
export const categoryUpdateService = data => {
    return request.put('/category', data);
};

// 删除分类
export const categoryDeleteService = id => {
    return request.delete('/category', {
        params: { id }
    });
};

// 空筛选不传给后端；分页和筛选统一通过查询字符串传递。
export const articleListService = ({ pageNum, pageSize, categoryId, state }) => request.get('/article', {
    params: {
        pageNum, pageSize,
        ...(categoryId != null && categoryId !== '' ? { categoryId } : {}),
        ...(state ? { state } : {})
    }
});

// @RequestBody 接收 JSON，字段名与后端 Article 实体类保持一致。
export const articleAddService = data => request.post('/article', data);

// 文件参数名必须是 file；浏览器自动生成 multipart 的 Content-Type 和 boundary。
export const articleCoverUploadService = file => {
    const data = new FormData();
    data.append('file', file);
    return request.post('/upload', data);
};
// 获取文章详情，供编辑时回显
export const articleDetailService = id => {
    return request.get('/article/detail', {
        params: { id }
    });
};

// 编辑文章，后端使用 @RequestBody 接收 JSON
export const articleUpdateService = data => {
    return request.put('/article', data);
};

// 删除文章，id 通过查询参数传递
export const articleDeleteService = id => {
    return request.delete('/article', {
        params: { id }
    });
};
