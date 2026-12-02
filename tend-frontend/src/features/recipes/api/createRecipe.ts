import type { Recipe } from '../../../types/Recipe'

export interface CreateRecipeRequest {
    name: string
    description: string
    servings: number
    ingredients: {
        usdaFdcId: string | null
        quantity: number
        unit: string
    }[]
    instructions: string[]
}

type ApiFetch = (
    input: string,
    init?: RequestInit
) => Promise<Response>

export async function createRecipe(
    apiFetch: ApiFetch,
    recipe: CreateRecipeRequest
): Promise<Recipe> {
    const response = await apiFetch('/api/recipes', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(recipe),
    })

    return response.json()
}