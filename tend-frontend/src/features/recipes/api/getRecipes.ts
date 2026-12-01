
import type { Recipe } from '../../../types/Recipe.ts'

export async function getRecipes(
    apiFetch: (
        endpoint: string,
        options?: RequestInit
    ) => Promise<Response>,
    signal?: AbortSignal
): Promise<Recipe[]> {

    const response = await apiFetch('/api/recipes', {
        signal
    })

    return response.json()
}
