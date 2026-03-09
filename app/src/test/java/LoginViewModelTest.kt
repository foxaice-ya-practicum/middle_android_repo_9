import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import ru.yandex.loginapp.LoginScreenState
import ru.yandex.loginapp.LoginViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: LoginViewModel


    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = createViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with empty fields sets EmptyFieldsError`() = runTest {
        val expectedState = LoginScreenState.EmptyFieldsError
        viewModel.login("", "")
        val actualState = viewModel.state.value
        assertEquals(expectedState, actualState)
    }

    @Test
    fun `login with invalid email sets EmailValidationError`() = runTest {
        val expectedState = LoginScreenState.EmailValidationError
        viewModel.login(INVALID_EMAIL, PASSWORD)
        val actualState = viewModel.state.value
        assertEquals(expectedState, actualState)
    }

    @Test
    fun `login with valid data sets Loading`() = runTest {
        val expectedState = LoginScreenState.Loading
        viewModel.login(VALID_EMAIL, PASSWORD)
        runCurrent()
        val actualState = viewModel.state.value
        assertEquals(expectedState, actualState)
    }

    @Test
    fun `login with valid data sets Loading then Success`() = runTest {
        viewModel.login(VALID_EMAIL, PASSWORD)

        runCurrent()
        assertEquals(LoginScreenState.Loading, viewModel.state.value)

        advanceUntilIdle()
        assertEquals(LoginScreenState.Success, viewModel.state.value)
    }

    private fun createViewModel() = LoginViewModel()

    private companion object {
        const val VALID_EMAIL = "test@test.test"
        const val INVALID_EMAIL = "INVALID_EMAIL"
        const val PASSWORD = "123456"
    }
}