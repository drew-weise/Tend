import { Utensils } from 'lucide-react'
import type { Recipe } from '../../../types/Recipe'

export default function RecipeCard({ recipe }: { recipe: Recipe }) {
    return (
        <div className="flex w-full min-w-0 items-center gap-3 rounded-2xl border border-primary/10 bg-white/40 p-3 sm:gap-4 sm:p-4">

            <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-xl bg-surface text-primary sm:h-16 sm:w-16">
                <Utensils size={24} strokeWidth={1.4} />
            </div>

            <div className="min-w-0 flex-1">
                <h3 className="truncate font-serif text-base text-ink sm:text-lg">
                    {recipe.name}
                </h3>
            </div>

        </div>
    )
}