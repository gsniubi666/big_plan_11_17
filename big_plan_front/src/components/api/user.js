import request from '@/components/utils/request.js'

//注册
export const registerService = (registerData) => {
    var params = new URLSearchParams()
    for (let key in registerData) {
        params.append(key, registerData[key])
    }
    return request.post('/user/register', params)
}
export const loginService = (loginData)=>{
    var params = new URLSearchParams()
    for(let key in loginData){
        params.append(key,loginData[key])
    }
    return request.post('/user/login',params)
}

//获取个人信息
export const userInfoGetService = ()=>{
    return request.get('/user/userInfo');
}

// 基本资料用 JSON；头像地址用查询参数；密码字段使用后端约定的下划线命名。
export const userInfoUpdateService = data => request.put('/user/update', data);
export const userAvatarUpdateService = avatarUrl => request.patch('/user/updateAvatar', null, { params: { avatarUrl } });
export const userPasswordUpdateService = data => request.patch('/user/updatePwd', data);
export const userAvatarUploadService = file => {
    const data = new FormData();
    data.append('file', file);
    return request.post('/upload', data);
};
