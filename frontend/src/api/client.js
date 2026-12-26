const RAW_API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const API_BASE_URL = RAW_API_URL.replace(/\/+$/, '');

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
        ...options.headers
      },
      ...options
    });
  } catch {
    throw new Error(
      `Could not reach the backend API at ${API_BASE_URL}. Make sure the Spring Boot server is running.`
    );
  }

  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json') ? await response.json() : null;

  if (!response.ok) {
    const error = new Error(data?.message || `Request failed with status ${response.status}.`);
    error.status = response.status;
    error.fieldErrors = data?.fieldErrors || null;
    throw error;
  }

  return data;
}

export function fetchRules(product, targetCountry) {
  const params = new URLSearchParams();
  if (product) params.set('product', product);
  if (targetCountry) params.set('targetCountry', targetCountry);
  const query = params.toString();
  return request(`/api/rules${query ? `?${query}` : ''}`);
}

export function fetchDemoPayload() {
  return request('/api/demo');
}

export function createAssessment(payload) {
  return request('/api/assessments', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export function explainAssessment(assessmentId) {
  return request(`/api/assessments/${assessmentId}/explain`, {
    method: 'POST'
  });
}

export { API_BASE_URL };
