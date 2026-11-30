import { useEffect, useState } from 'react'
import { useApi } from '../../../hooks/useApi'

interface FoodResult {
    usdaFdcId: string | null
    name: string
}

interface Props {
    name: string
    selected: boolean
    label: string
    onQueryChange: (query: string) => void
    onSelect: (food: FoodResult) => void
}

export default function IngredientFoodSearch({ name, selected, label, onQueryChange, onSelect }: Props) {
    const { apiFetch } = useApi()
    const [results, setResults] = useState<FoodResult[]>([])
    const [status, setStatus] = useState('')

    useEffect(() => {
        const controller = new AbortController()
        const query = name.trim()
        if (selected || query.length < 2) return

        const timer = window.setTimeout(async () => {
            setStatus('Searching foods…')
            try {
                const response = await apiFetch(
                    `/api/foods/search?q=${encodeURIComponent(query)}`, { signal: controller.signal }
                )
                if (!response.ok) throw new Error('Search failed')
                const usda: { fdcId: string; description: string }[] = await response.json()
                const foods: FoodResult[] = usda.map(food => ({
                    usdaFdcId: food.fdcId, name: food.description,
                }))
                if (!controller.signal.aborted) {
                    setResults(foods)
                    setStatus(foods.length ? '' : 'No matching foods. Try another search.')
                }
            } catch {
                if (!controller.signal.aborted) {
                    setResults([])
                    setStatus('Could not search foods. Edit the search to try again.')
                }
            }
        }, 300)
        return () => {
            window.clearTimeout(timer)
            controller.abort()
        }
    }, [name, selected, apiFetch])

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
            {selected ? (
                <p className="mt-2 text-xs text-primary">Selected food. Edit the name to search again.</p>
            ) : name.trim().length >= 2 ? (
                <div>
                    <p role="status" className="mt-2 text-xs text-primary">{status || 'Choose a food from the results.'}</p>
                    {results.length > 0 && (
                        <ul aria-label={`${label} results`} className="mt-2 max-h-60 overflow-y-auto rounded-xl border border-primary/15 bg-white">
                            {results.map(food => (
                                <li key={food.usdaFdcId}>
                                    <button type="button" onClick={() => onSelect(food)}
                                        className="w-full px-4 py-3 text-left text-sm hover:bg-surface focus:bg-surface">
                                        {food.name}
                                    </button>
                                </li>
                            ))}
                        </ul>
                    )}
                </div>
            ) : (
                <p className="mt-2 text-xs text-primary">Type at least two characters, then select a food.</p>
            )}
        </div>
    )
}
