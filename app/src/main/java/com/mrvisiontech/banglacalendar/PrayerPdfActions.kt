package com.mrvisiontech.banglacalendar
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.os.CancellationSignal
import android.print.*
import android.os.Bundle
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
object PrayerPdfActions {
 fun create(context:Context,report:String,theme:Int,name:String):File {
  val root=File(context.cacheDir,"prayer_pdf").apply{mkdirs()}
  root.listFiles()?.filter{System.currentTimeMillis()-it.lastModified()>86400000L}?.forEach{it.delete()}
  val file=File.createTempFile(name.removeSuffix(".pdf")+"-",".pdf",root)
  val pdf=PdfDocument()
  try {if(HijriPdfTable.accepts(report))HijriPdfTable.draw(pdf,report,theme) else PrayerPdfTable.draw(pdf,report,theme);file.outputStream().use{pdf.writeTo(it)}} catch(e:Exception){file.delete();throw e} finally{pdf.close()}
  return file
 }
 fun preview(file:File):Bitmap {
  val fd=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY)
  val renderer=try{PdfRenderer(fd)}catch(e:Exception){fd.close();throw e}
  return renderer.use{r->r.openPage(0).use{page->val bitmap=Bitmap.createBitmap(page.width*2,page.height*2,Bitmap.Config.ARGB_8888);try{bitmap.eraseColor(android.graphics.Color.WHITE);page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);bitmap}catch(e:Exception){bitmap.recycle();throw e}}}
 }
 fun share(context:Context,file:File,title:String){
  val uri=FileProvider.getUriForFile(context,context.packageName+".pdfprovider",file)
  val intent=Intent(Intent.ACTION_SEND).apply{type="application/pdf";putExtra(Intent.EXTRA_STREAM,uri);clipData=android.content.ClipData.newRawUri("PDF",uri);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)}
  context.startActivity(Intent.createChooser(intent,title))
 }
 fun print(context:Context,file:File,name:String){
  val manager=context.getSystemService(Context.PRINT_SERVICE) as PrintManager
  manager.print(name,object:PrintDocumentAdapter(){
   override fun onLayout(oldAttributes:PrintAttributes?,newAttributes:PrintAttributes?,signal:CancellationSignal,callback:LayoutResultCallback,extras:Bundle?){
    if(signal.isCanceled){callback.onLayoutCancelled();return}
    callback.onLayoutFinished(PrintDocumentInfo.Builder(name).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(1).build(),oldAttributes!=newAttributes)
   }
   override fun onWrite(pages:Array<out PageRange>,destination:ParcelFileDescriptor,signal:CancellationSignal,callback:WriteResultCallback){
    if(signal.isCanceled){callback.onWriteCancelled();return}
    if(!pages.any{it.start<=0 && it.end>=0}){callback.onWriteFailed("No selected page");return}
    try {ParcelFileDescriptor.AutoCloseOutputStream(destination).use{out->file.inputStream().use{it.copyTo(out)}};if(signal.isCanceled)callback.onWriteCancelled() else callback.onWriteFinished(arrayOf(PageRange(0,0)))} catch(e:Exception){callback.onWriteFailed(e.message)}
   }
  },PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).setColorMode(PrintAttributes.COLOR_MODE_COLOR).build())
 }
}
