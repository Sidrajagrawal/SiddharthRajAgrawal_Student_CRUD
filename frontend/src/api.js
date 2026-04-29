const API_BASE_URL = 'http://localhost:8080/students';


const handleResponse = async (response) => {
    const json = await response.json();
    if (json.status === 'error') {
        throw new Error(json.message || 'An error occurred');
    }
    return json.data;
};

export const fetchStudents = async (page = 0, size = 20) => {
    const response = await fetch(`${API_BASE_URL}?page=${page}&size=${size}`);
    return handleResponse(response);
};

export const createStudent = async (student) => {
    const response = await fetch(API_BASE_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(student),
    });
    return handleResponse(response);
};

export const updateStudent = async (id, student) => {
    const response = await fetch(`${API_BASE_URL}/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(student),
    });
    return handleResponse(response);
};

export const deleteStudent = async (id) => {
    const response = await fetch(`${API_BASE_URL}/${id}`, {
        method: 'DELETE',
    });
    return handleResponse(response);
};