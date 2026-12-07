package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

/**
 * Utilitário responsável por extrair o arquivo APK instalado do aplicativo
 * e permitir compartilhá-lo ou salvá-lo para instalação em outro smartphone Android.
 */
object ApkShareHelper {

    private const val DEFAULT_APK_NAME = "PregueAPalavra.apk"

    /**
     * Localiza o arquivo .apk de instalação do pacote atual.
     */
    fun getSourceApkFile(context: Context): File? {
        return try {
            val sourcePath = context.applicationInfo.sourceDir
            if (!sourcePath.isNullOrBlank()) {
                val file = File(sourcePath)
                if (file.exists() && file.canRead()) {
                    return file
                }
            }
            // Alternativa caso sourceDir não esteja disponível diretamente
            val packageCodePath = context.packageCodePath
            if (!packageCodePath.isNullOrBlank()) {
                val file = File(packageCodePath)
                if (file.exists() && file.canRead()) {
                    return file
                }
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Retorna o tamanho aproximado legível do arquivo APK (ex: "18.5 MB").
     */
    fun getApkSizeFormatted(context: Context): String {
        val file = getSourceApkFile(context) ?: return "Tamanho indisponível"
        val bytes = file.length()
        return formatBytes(bytes)
    }

    /**
     * Retorna a versão atual do aplicativo instalada.
     */
    fun getAppVersion(context: Context): String {
        return try {
            val pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            pInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    /**
     * Copia o APK original do sistema para um arquivo em cache seguro pronto para compartilhamento via FileProvider.
     */
    suspend fun prepareApkForShare(
        context: Context,
        onProgress: ((Float) -> Unit)? = null
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val sourceApk = getSourceApkFile(context)
                ?: return@withContext Result.failure(IllegalStateException("Arquivo APK não foi encontrado no sistema."))

            val cacheDir = context.cacheDir
            val targetFile = File(cacheDir, "PregueAPalavra_Instalador.apk")

            val totalBytes = sourceApk.length()
            var bytesCopied = 0L

            FileInputStream(sourceApk).use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(64 * 1024) // 64 KB buffer
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        bytesCopied += bytesRead
                        if (totalBytes > 0 && onProgress != null) {
                            val progress = (bytesCopied.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                            onProgress(progress)
                        }
                    }
                    output.flush()
                }
            }

            Result.success(targetFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Copia o APK para um OutputStream aberto (ex: através do Storage Access Framework / CreateDocument).
     */
    suspend fun copyApkToOutputStream(
        context: Context,
        outputStream: OutputStream
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val sourceApk = getSourceApkFile(context)
                ?: return@withContext Result.failure(IllegalStateException("Arquivo APK não encontrado."))

            FileInputStream(sourceApk).use { input ->
                outputStream.use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                    output.flush()
                }
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cria e dispara a Intent padrão do Android para compartilhar o arquivo APK
     * para outros celulares através de WhatsApp, Telegram, Bluetooth, Google Drive,
     * Compartilhamento por Proximidade (Nearby Share / Quick Share), etc.
     */
    fun launchShareIntent(context: Context, apkFile: File) {
        try {
            val authority = "${context.packageName}.fileprovider"
            val uri: Uri = FileProvider.getUriForFile(context, authority, apkFile)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Instalador APK do Aplicativo Pregue a Palavra"
                )
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Olá! Estou compartilhando com você o arquivo de instalação (APK) do aplicativo Pregue a Palavra (Pr Jean Paulo da Silva).\n\n" +
                            "Para instalar no seu celular:\n" +
                            "1. Toque no arquivo recebido para baixar e abrir.\n" +
                            "2. Se o Android pedir, autorize a opção 'Instalar aplicativos de fontes desconhecidas'.\n" +
                            "3. Toque em 'Instalar'. O app funcionará 100% offline com Bíblia, estudos e leitor de sermões por voz!"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Compartilhar Aplicativo (APK) para outro celular")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "Erro ao iniciar compartilhamento: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format("%.2f GB", gb)
            mb >= 1.0 -> String.format("%.1f MB", mb)
            kb >= 1.0 -> String.format("%.1f KB", kb)
            else -> "$bytes B"
        }
    }
}
