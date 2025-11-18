package si.uni_lj.fri.pbd.miniapp3.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import si.uni_lj.fri.pbd.miniapp3.ui.favorites.FavoritesFragment
import si.uni_lj.fri.pbd.miniapp3.ui.search.SearchFragment

class SectionsPagerAdapter {
    class SectionsPagerAdapter(fa: FragmentActivity) : FragmentStateAdapter(fa) {

        override fun getItemCount(): Int = 2

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> SearchFragment()
                1 -> FavoritesFragment()
                else -> throw IllegalStateException("Invalid position $position")
            }
        }

        fun getPageTitle(position: Int): CharSequence {
            return when (position) {
                0 -> "SEARCH RECIPE BY INGREDIENT"
                1 -> "FAVOURITE RECIPES"
                else -> ""
            }
        }
    }
}