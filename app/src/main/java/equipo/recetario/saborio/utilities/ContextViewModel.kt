package equipo.recetario.saborio.utilities

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

class ContextViewModelFactory<VM : ViewModel>(
    private val context: Context,
    private val viewModelClass: Class<VM>,
    private val creator: (Context) -> VM
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(viewModelClass)) {
            "Unsupported ViewModel type: ${modelClass.name}"
        }
        return checkNotNull(modelClass.cast(creator(context)))
    }
}

@Composable
inline fun <reified VM : ViewModel> contextViewModel(
    noinline creator: (Context) -> VM
): VM {
    val context = LocalContext.current
    val factory = remember(context) {
        ContextViewModelFactory(context, VM::class.java, creator)
    }
    return viewModel(factory = factory)
}
