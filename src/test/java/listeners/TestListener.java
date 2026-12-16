package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import tests.BaseTest;
import utils.AwsS3Uploader;

import java.io.File;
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
        // 1. Registra el fallo (usa el mismo nombre de variable que en onTestSuccess)
        testReport.get().log(Status.FAIL, "Prueba fallida: " + result.getThrowable());

        // 2. Toma captura SOLO si la prueba hereda de BaseTest (pruebas Web)
        if (result.getInstance() instanceof BaseTest) {
            BaseTest baseTest = (BaseTest) result.getInstance();
            WebDriver driver = baseTest.getDriver();

            if (driver != null) {
                String rutaCaptura = tomarCaptura(driver, result.getMethod().getMethodName());
                if (rutaCaptura != null) {
                    testReport.get().addScreenCaptureFromPath(rutaCaptura);
                }
            }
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

            // --- NUEVO: Subir la misma captura a AWS S3 ---
            AwsS3Uploader.subirEvidencia(archivoDestino, nombreArchivo);

        } catch (Exception e) { // Cambiamos IOException por Exception para capturar también errores de AWS
            System.err.println("Error al guardar o subir evidencia a S3: " + e.getMessage());
            e.printStackTrace();
        }
        return rutaRelativa;
    }

    // Prueba de API pueda enviarle su respuesta formateada en un bloque de código dentro del reporte
    public static void adjuntarJsonEnReporte(String titulo, String json) {
        if (testReport.get() != null && json != null && !json.isEmpty()) {
            testReport.get().info(titulo);
            testReport.get().info(MarkupHelper.createCodeBlock(json, CodeLanguage.JSON));
        }
    }


}

