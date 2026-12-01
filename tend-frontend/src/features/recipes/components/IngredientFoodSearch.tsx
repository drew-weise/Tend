import { useEffect, useState } from 'react'
import { useApi } from '../../../hooks/useApi'

interface FoodResult {
    usdaFdcId: string | null
    name: string
}

interface UsdaFood {
    fdcId: string
    description: string
}

interface Props {
    name: string
    selected: boolean
    label: string
    onQueryChange: (query: string) => void
    onSelect: (food: FoodResult) => void
}

export default function IngredientFoodSearch({
                                                 name,
                                                 selected,
                                                 label,
                                                 onQueryChange,
                                                 onSelect,
                                             }: Props) {
    const { apiFetch } = useApi()
    const [results, setResults] = useState<UsdaFood[]>([])
    const [status, setStatus] = useState('')

    const query = name.trim()
    const canSearch = !selected && query.length >= 2

    useEffect(() => {
        if (!canSearch) return

        const controller = new AbortController()

        const timer = setTimeout(async () => {
            setStatus('Searching foods…')

            try {
                const response = await apiFetch(
                    `/api/foods/search?q=${encodeURIComponent(query)}`,
                    { signal: controller.signal }
                )

                const foods: UsdaFood[] = await response.json()

                if (controller.signal.aborted) return

                setResults(foods)
                setStatus(
                    foods.length
                        ? 'Choose a food from the results.'
                        : 'No matching foods.'
                )
            } catch {
                if (controller.signal.aborted) return

                setResults([])
                setStatus('Could not search foods.')
            }
        }, 150)

        return () => {
            clearTimeout(timer)
            controller.abort()
        }
    }, [query, canSearch, apiFetch])

    return (
        <div>
            <input
                value={name}
                onChange={event => {
                    setResults([])
                    setStatus('')
                    onQueryChange(event.target.value)
                }}
                placeholder="Search USDA foods…"
                aria-label={label}
                aria-required="true"
                autoComplete="off"
                className="w-full min-w-0 rounded-xl border border-primary/15 bg-white/70 px-4 py-3 text-sm text-ink outline-none placeholder:text-primary/50 focus:border-primary/60"
            />

            <p role="status" className="mt-2 text-xs text-primary">
                {selected
                    ? 'Selected food. Edit the name to search again.'
                    : canSearch
                        ? status || 'Choose a food from the results.'
                        : 'Type at least two characters, then select a food.'}
            </p>

            {canSearch && results.length > 0 && (
                <ul
                    aria-label={`${label} results`}
                    className="mt-2 max-h-60 overflow-y-auto rounded-xl border border-primary/15 bg-white"
                >
                    {results.map(food => (
                        <li key={food.fdcId}>
                            <button
                                type="button"
                                onClick={() => onSelect({
                                    usdaFdcId: food.fdcId,
                                    name: food.description,
                                })}
                                className="w-full px-4 py-3 text-left text-sm hover:bg-surface focus:bg-surface"
                            >
                                {food.description}
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    )
}