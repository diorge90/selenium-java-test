package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import tests.BaseTest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TestListener implements ITestListener {
    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> testReport = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        // Configura el reporte visual en la carpeta target/reportes
        ExtentSparkReporter spark = new ExtentSparkReporter("target/reportes/ReporteEjecucion.html");
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("Reporte de Automatizacion QA");
        spark.config().setReportName("Resultados de Pruebas Selenium");

        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = extent.createTest(result.getMethod().getMethodName());
        testReport.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        testReport.get().log(Status.PASS, "Prueba exitosa");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        testReport.get().log(Status.FAIL, "La prueba falló: " + result.getThrowable());

        // Obtiene el driver de la prueba que falló y toma captura de pantalla
        Object instanciaTest = result.getInstance();
        WebDriver driver = ((BaseTest) instanciaTest).getDriver();

        if (driver != null) {
            String rutaCaptura = tomarCaptura(driver, result.getMethod().getMethodName());
            // Adjunta la imagen directamente dentro del reporte HTML
            testReport.get().addScreenCaptureFromPath(rutaCaptura);
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        // Guarda y cierra el archivo del reporte al terminar toda la suite
        if (extent != null) {
            extent.flush();
        }
    }

    private String tomarCaptura(WebDriver driver, String nombreTest) {
        String fecha = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String nombreArchivo = nombreTest + "_" + fecha + ".png";
        String rutaRelativa = "capturas/" + nombreArchivo;
        File archivoDestino = new File("target/reportes/" + rutaRelativa);

        try {
            archivoDestino.getParentFile().mkdirs();
            File captura = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(captura.toPath(), archivoDestino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return rutaRelativa;
    }
}

